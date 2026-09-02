package com.globaltrade.scm.ejb.timer;

import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.service.AsyncAuditLoggerBean;
import jakarta.ejb.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

@Singleton
@Startup
public class RouteOptimizationTimerBean {

    private static final Logger LOGGER = Logger.getLogger(RouteOptimizationTimerBean.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @EJB
    private AsyncAuditLoggerBean auditLogger;

    @Schedule(minute = "*/5", hour = "*", persistent = true)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void optimizeRoutes() {
        LOGGER.info("[TIMER] Running Route Optimization Service...");

        List<ShipmentStatus> activeStatuses = List.of(ShipmentStatus.IN_TRANSIT, ShipmentStatus.DELAYED);

        List<Shipment> activeShipments = em.createQuery(
                "SELECT s FROM Shipment s WHERE s.status IN :statuses", Shipment.class)
                .setParameter("statuses", activeStatuses)
                .getResultList();

        for (Shipment s : activeShipments) {
            double baseScore = 100.0;

            // Penalty for delayed status
            if (s.getStatus() == ShipmentStatus.DELAYED) {
                baseScore -= 30.0;
            }

            // Penalty for approaching delivery deadline
            if (s.getEstimatedDelivery() != null && LocalDateTime.now().isAfter(s.getEstimatedDelivery())) {
                long hoursOverdue = Duration.between(s.getEstimatedDelivery(), LocalDateTime.now()).toHours();
                baseScore -= Math.min(40.0, hoursOverdue * 2.0);
            }

            // Penalty if customs record is uncleared or missing
            if (s.getCustomsRecord() != null && !s.getCustomsRecord().isCleared()) {
                baseScore -= 20.0;
            }

            s.setRouteScore(Math.max(0.0, baseScore));

            if (baseScore < 60.0) {
                s.setNeedsReroute(true);
                s.setRoutePriority(1); // Escalated priority
                LOGGER.warning(String.format("Shipment '%s' route score dropped to %.1f! Flagged for re-routing.", s.getTrackingNumber(), baseScore));
            } else {
                s.setNeedsReroute(false);
                s.setRoutePriority(3); // Normal priority
            }

            em.merge(s);
        }

        em.flush();
        auditLogger.logAsync("RouteOptimizationTimerBean.optimizeRoutes", "SYSTEM_TIMER", "SYSTEM",
                "SUCCESS", "Evaluated routes for " + activeShipments.size() + " active shipments.", 0L);
    }
}
