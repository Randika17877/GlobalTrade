package com.globaltrade.scm.ejb.timer;

import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;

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
@Startup
public class ShipmentTrackingTimerBean {

    private static final Logger LOGGER = Logger.getLogger(ShipmentTrackingTimerBean.class.getName());
    private static final String CUSTOMS_DEADLINE_INFO_PREFIX = "CUSTOMS_DEADLINE:";

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Resource
    private TimerService timerService;

    @EJB
    private com.globaltrade.scm.ejb.service.AlertServiceBean alertService;

    @PostConstruct
    public void init() {
        LOGGER.info("ShipmentTrackingTimerBean starting - declarative sweep timer will be registered automatically; " +
                "programmatic customs-deadline timers are created on demand via createCustomsDeadlineTimer().");
    }

    @Schedule(second = "*/30", minute = "*", hour = "*", persistent = false,
            info = "shipment-delay-sweep")
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void scheduledStatusSweep() {
        List<Shipment> overdue = em.createNamedQuery("Shipment.findOverdue", Shipment.class)
                .setParameter("now", LocalDateTime.now())
                .getResultList();

        for (Shipment shipment : overdue) {
            shipment.setStatus(ShipmentStatus.DELAYED);
            LOGGER.log(Level.WARNING, "Shipment ''{0}'' flagged DELAYED - estimated delivery {1} has passed.",
                    new Object[]{shipment.getTrackingNumber(), shipment.getEstimatedDelivery()});
            if (alertService != null) {
                alertService.raiseAlert("DELAY", "WARNING", "Shipment delayed: estimated delivery passed", shipment.getTrackingNumber());
            }
        }

        if (!overdue.isEmpty()) {
            LOGGER.log(Level.INFO, "Delay sweep complete: {0} shipment(s) flagged.", overdue.size());
        }
    }

    public void createCustomsDeadlineTimer(Shipment shipment) {
        if (shipment.getCustomsRecord() == null || shipment.getCustomsRecord().getClearanceDeadline() == null) {
            return;
        }
        LocalDateTime deadline = shipment.getCustomsRecord().getClearanceDeadline();
        java.util.Date deadlineDate = java.sql.Timestamp.valueOf(deadline);

        TimerConfig config = new TimerConfig(CUSTOMS_DEADLINE_INFO_PREFIX + shipment.getTrackingNumber(), true);
        timerService.createSingleActionTimer(deadlineDate, config);

        LOGGER.log(Level.INFO, "Programmatic customs-deadline timer created for shipment ''{0}'' at {1}",
                new Object[]{shipment.getTrackingNumber(), deadline});
    }

    @Timeout
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void handleTimeout(Timer timer) {
        Object info = timer.getInfo();
        if (info == null) {
            return;
        }
        String infoStr = info.toString();

        if (infoStr.startsWith(CUSTOMS_DEADLINE_INFO_PREFIX)) {
            String trackingNumber = infoStr.substring(CUSTOMS_DEADLINE_INFO_PREFIX.length());
            handleCustomsDeadlineExpired(trackingNumber);
        } else {
            LOGGER.log(Level.FINE, "Timer fired with unrecognised info ''{0}''; ignoring.", infoStr);
        }
    }

    private void handleCustomsDeadlineExpired(String trackingNumber) {
        try {
            Shipment shipment = em.createNamedQuery("Shipment.findByTrackingNumber", Shipment.class)
                    .setParameter("trackingNumber", trackingNumber)
                    .getSingleResult();

            if (shipment.getCustomsRecord() != null && !shipment.getCustomsRecord().isCleared()) {
                shipment.setStatus(ShipmentStatus.EXCEPTION);
                LOGGER.log(Level.SEVERE,
                        "Customs clearance deadline EXPIRED for shipment ''{0}'' without clearance - marked EXCEPTION.",
                        trackingNumber);
                if (alertService != null) {
                    alertService.raiseAlert("CUSTOMS", "CRITICAL", "Customs clearance deadline expired", trackingNumber);
                }
            }
        } catch (Exception ex) {

            LOGGER.log(Level.WARNING, "Customs deadline timer fired for unknown shipment ''{0}''", trackingNumber);
        }
    }
}
