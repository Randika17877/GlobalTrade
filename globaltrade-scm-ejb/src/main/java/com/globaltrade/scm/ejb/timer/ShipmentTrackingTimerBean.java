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

/**
 * Automates shipment-status monitoring using <b>both</b> declarative and
 * programmatic EJB timers, so the two approaches can be compared directly
 * within one bean for the critical-analysis report:
 * <ul>
 *   <li><b>Declarative timer</b> ({@link #scheduledStatusSweep()}, via
 *       {@code @Schedule}): a simple, fixed calendar-based schedule
 *       ("every 30 seconds") that needs no programmatic setup and is
 *       trivially readable from the annotation alone. It is
 *       <b>non-persistent</b> ({@code persistent = false}) because a
 *       missed sweep on server restart is harmless - the next sweep 30
 *       seconds later will catch the same overdue shipments.</li>
 *   <li><b>Programmatic timer</b> ({@link #createCustomsDeadlineTimer(Shipment)},
 *       created via {@link TimerService}): used for
 *       <em>per-shipment, data-driven</em> customs-clearance deadlines
 *       that cannot be known at deployment time (they depend on each
 *       shipment's {@code CustomsRecord.clearanceDeadline}). This is
 *       exactly the scenario where declarative {@code @Schedule} cannot
 *       help, since it has no way to parameterise a schedule per
 *       business entity at runtime.</li>
 * </ul>
 * Both timer types converge on a single {@code @Timeout} callback
 * ({@link #handleTimeout(Timer)}), which branches on
 * {@link Timer#getInfo()} to determine which logical timer fired -
 * illustrating that a Singleton bean can service multiple concurrent
 * timers of different kinds through one callback method.
 * <p>
 * <b>Reliability in a globally distributed deployment</b>: in a clustered
 * Payara deployment, EJB Timer Service (when backed by the database-based
 * persistent timer store) ensures a persistent timer fires exactly once
 * cluster-wide even if the node that created it fails over, which is why
 * the customs-deadline timer is created with {@code persistent = true}
 * despite the extra database overhead that entails - the cost is
 * justified because missing a live customs deadline has real commercial
 * and compliance consequences, unlike the routine status sweep above.
 */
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

    /**
     * Declarative, calendar-based automatic timer. Sweeps for shipments
     * whose estimated delivery has passed and flags them as
     * {@link ShipmentStatus#DELAYED} so downstream alerting can pick
     * them up.
     */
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

    /**
     * Programmatically creates a one-off, persistent timer keyed to a
     * specific shipment's customs clearance deadline. Called by business
     * code (e.g. {@code ShipmentServiceBean}) the moment a
     * {@link CustomsRecord} with a deadline is attached to a shipment.
     */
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
            // A missing shipment at timeout time is unusual but not catastrophic -
            // log and let the timer be cleaned up rather than propagating a system exception.
            LOGGER.log(Level.WARNING, "Customs deadline timer fired for unknown shipment ''{0}''", trackingNumber);
        }
    }
}
