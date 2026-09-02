package com.globaltrade.scm.ejb.timer;

import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.service.InventoryServiceBean;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Recalculates vendor performance scores on a recurring schedule, driving
 * the {@code performanceScore} field read by
 * {@code VendorValidationInterceptor}. Also demonstrates a second,
 * independent programmatic timer alongside {@link ShipmentTrackingTimerBean}
 * to show that multiple Singleton timer beans can coexist without
 * contention, since each Singleton instance serialises its own timer
 * callbacks independently.
 * <p>
 * <b>Persistence and clustering</b>: this timer is created with
 * {@code persistent = true}. In a clustered Payara deployment the
 * persistent timer is stored in the shared timer database and is
 * guaranteed to fire on exactly one cluster member even after a
 * failover, which matters here because vendor performance scores feed
 * directly into whether a vendor is allowed to be used for new shipments
 * - firing this evaluation twice (once per node) would be wasteful but
 * not incorrect, whereas <em>never</em> firing it after a failover would
 * let a degraded vendor's score go stale indefinitely.
 * <p>
 * <b>Timeout callback optimisation</b>: the callback recalculates scores
 * for all active vendors in a single query plus a bulk in-memory pass,
 * rather than one query per vendor, to keep the transaction short-lived
 * even as the vendor base grows - an important consideration since a
 * long-running timeout callback holds a container thread and a database
 * transaction for its entire duration.
 */
@Singleton
public class InventoryReplenishTimerBean {

    private static final Logger LOGGER = Logger.getLogger(InventoryReplenishTimerBean.class.getName());
    private static final String VENDOR_EVALUATION_TIMER_INFO = "VENDOR_PERFORMANCE_EVALUATION";

    /** Every 15 minutes - frequent enough to react to a bad run of deliveries, cheap enough not to hurt the DB. */
    private static final long INTERVAL_MILLIS = 15L * 60L * 1000L;

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Resource
    private TimerService timerService;

    @EJB
    private InventoryServiceBean inventoryService;

    @PostConstruct
    public void init() {
        boolean alreadyScheduled = timerService.getTimers().stream()
                .anyMatch(t -> VENDOR_EVALUATION_TIMER_INFO.equals(t.getInfo()));

        if (!alreadyScheduled) {
            TimerConfig config = new TimerConfig(VENDOR_EVALUATION_TIMER_INFO, true);
            timerService.createIntervalTimer(INTERVAL_MILLIS, INTERVAL_MILLIS, config);
            LOGGER.info("Programmatic persistent interval timer created for vendor performance evaluation " +
                    "(every 15 minutes).");
        } else {
            LOGGER.info("Vendor performance evaluation timer already exists (recovered after restart/failover) - " +
                    "not creating a duplicate.");
        }
    }

    @EJB
    private com.globaltrade.scm.ejb.service.AlertServiceBean alertService;

    @Timeout
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void evaluateVendorPerformance(Timer timer) {
        List<Vendor> activeVendors = em.createNamedQuery("Vendor.findActive", Vendor.class).getResultList();
        LocalDateTime now = LocalDateTime.now();

        for (Vendor vendor : activeVendors) {
            double newScore = calculateScore(vendor);
            vendor.setPerformanceScore(newScore);
            vendor.setLastEvaluated(now);

            if (newScore < 40.0) {
                LOGGER.log(Level.WARNING,
                        "Vendor ''{0}'' performance score dropped to {1} - future validated operations will be blocked.",
                        new Object[]{vendor.getName(), newScore});
                if (alertService != null) {
                    alertService.raiseAlert("VENDOR_PERFORMANCE", "WARNING", "Vendor performance score dropped below threshold: " + newScore, vendor.getName());
                }
            }
        }

        LOGGER.log(Level.INFO, "Vendor performance evaluation complete for {0} active vendor(s).",
                activeVendors.size());

        // ── Automated Inventory Replenishment ────────────────────────────────
        inventoryService.autoReplenishLowStockItems();
        if (alertService != null) {
            for (com.globaltrade.scm.ejb.entity.InventoryItem lowItem : inventoryService.checkReorderLevels()) {
                alertService.raiseAlert("LOW_STOCK", "WARNING", "Low stock level detected for SKU " + lowItem.getSkuCode(), lowItem.getSkuCode());
            }
        }
    }

    /**
     * Simple weighted-delay heuristic: starts at 100 and loses 5 points
     * per currently delayed/exception shipment, floored at 0. A real
     * deployment would incorporate on-time-delivery-rate history, but
     * this keeps the timeout callback O(shipments-for-this-vendor)
     * rather than requiring a separate analytics pipeline.
     */
    private double calculateScore(Vendor vendor) {
        long problemShipments = vendor.getShipments().stream()
                .filter(s -> s.getStatus() == com.globaltrade.scm.common.enums.ShipmentStatus.DELAYED
                        || s.getStatus() == com.globaltrade.scm.common.enums.ShipmentStatus.EXCEPTION)
                .count();

        double score = 100.0 - (problemShipments * 5.0);
        return Math.max(0.0, score);
    }
}
