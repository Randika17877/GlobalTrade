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

@Singleton
public class InventoryReplenishTimerBean {

    private static final Logger LOGGER = Logger.getLogger(InventoryReplenishTimerBean.class.getName());
    private static final String VENDOR_EVALUATION_TIMER_INFO = "VENDOR_PERFORMANCE_EVALUATION";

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

        inventoryService.autoReplenishLowStockItems();
        if (alertService != null) {
            for (com.globaltrade.scm.ejb.entity.InventoryItem lowItem : inventoryService.checkReorderLevels()) {
                alertService.raiseAlert("LOW_STOCK", "WARNING", "Low stock level detected for SKU " + lowItem.getSkuCode(), lowItem.getSkuCode());
            }
        }
    }

    private double calculateScore(Vendor vendor) {
        long problemShipments = vendor.getShipments().stream()
                .filter(s -> s.getStatus() == com.globaltrade.scm.common.enums.ShipmentStatus.DELAYED
                        || s.getStatus() == com.globaltrade.scm.common.enums.ShipmentStatus.EXCEPTION)
                .count();

        double score = 100.0 - (problemShipments * 5.0);
        return Math.max(0.0, score);
    }
}
