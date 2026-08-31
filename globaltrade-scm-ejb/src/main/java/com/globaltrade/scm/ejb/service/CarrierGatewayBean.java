package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.exception.CarrierServiceUnavailableException;
import com.globaltrade.scm.ejb.entity.DispatchRetryRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.interceptor.LogisticsAuditInterceptor;

import jakarta.annotation.Resource;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.*;
import jakarta.interceptor.Interceptors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Simulates integration with external carrier APIs (Maersk, FedEx, DHL)
 * and implements a <b>fault-tolerant circuit-breaker with exponential
 * back-off retry queue</b>.
 * <p>
 * <b>Exception handling architecture:</b>
 * <ul>
 *   <li>{@link CarrierServiceUnavailableException} is annotated
 *       {@code @ApplicationException(rollback=false)}: the caller
 *       <em>can</em> catch it and decide to commit a retry record to the
 *       database rather than rolling everything back. This gives the
 *       system resilience — the retry queue entry is a durable record
 *       of the outstanding work.</li>
 *   <li>If even the retry-queue write fails, the method calls
 *       {@code sessionContext.setRollbackOnly()} explicitly (in a CMT
 *       context) to mark the entire transaction for rollback, preventing
 *       the shipment from being created without a corresponding carrier
 *       booking.</li>
 *   <li>The retry timer runs as a persistent EJB interval timer so that
 *       pending retries survive application server restarts — important
 *       for production-grade carrier SLA tracking.</li>
 * </ul>
 * <p>
 * <b>Circuit-breaker pattern:</b> A consecutive failure counter per carrier
 * code tracks how many times a specific carrier has failed. When the counter
 * exceeds the threshold ({@code MAX_CONSECUTIVE_FAILURES}), the circuit
 * "opens" and subsequent dispatch attempts for that carrier are immediately
 * rejected without making a network call, protecting the thread pool from
 * being saturated by long-running timeout waits.
 */
@Stateless
@Interceptors(LogisticsAuditInterceptor.class)
public class CarrierGatewayBean {

    private static final Logger LOGGER = Logger.getLogger(CarrierGatewayBean.class.getName());

    /** Number of consecutive failures before circuit-breaker opens for a carrier. */
    private static final int MAX_CONSECUTIVE_FAILURES = 3;


    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    @EJB
    private AsyncAuditLoggerBean auditLogger;

    // In a real system this would be a distributed cache or database table;
    // kept in-memory here to demonstrate the circuit-breaker concept.
    private final java.util.concurrent.ConcurrentHashMap<String, Integer> failureCounters =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Attempts to dispatch a shipment via the specified carrier's API.
     * <p>
     * On success: updates the shipment to {@code IN_TRANSIT}.
     * On transient failure ({@link CarrierServiceUnavailableException}):
     *   - Persists a {@link DispatchRetryRecord} for async retry.
     *   - Does NOT roll back the shipment record (rollback=false on the exception).
     *   - Logs a WARNING for operations team alerting.
     * On permanent failure (open circuit): throws
     *   {@code CarrierServiceUnavailableException} immediately.
     *
     * @param trackingNumber Shipment to dispatch.
     * @param carrierCode    Target carrier identifier (e.g. "MAERSK", "FEDEX", "DHL").
     * @throws CarrierServiceUnavailableException on transient or permanent carrier failure.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    @RolesAllowed({"LOGISTICS_COORDINATOR", "SYSTEM_ADMIN"})
    public void dispatchViaCarrier(String trackingNumber, String carrierCode)
            throws CarrierServiceUnavailableException {

        // ── Circuit-breaker: open circuit check ───────────────────────────────
        int consecutiveFailures = failureCounters.getOrDefault(carrierCode, 0);
        if (consecutiveFailures >= MAX_CONSECUTIVE_FAILURES) {
            LOGGER.log(Level.SEVERE,
                    "[CARRIER][CIRCUIT-OPEN] Carrier ''{0}'' circuit breaker OPEN. "
                    + "Upstream failures: {1}. Rejecting dispatch for ''{2}'' without network call.",
                    new Object[]{carrierCode, consecutiveFailures, trackingNumber});
            throw new CarrierServiceUnavailableException(carrierCode, 503,
                    "Circuit breaker open after " + consecutiveFailures + " consecutive failures.");
        }

        // ── Locate the shipment ───────────────────────────────────────────────
        Shipment shipment = em.createNamedQuery("Shipment.findByTrackingNumber", Shipment.class)
                .setParameter("trackingNumber", trackingNumber)
                .getResultStream()
                .findFirst()
                .orElseThrow(() -> new EJBException("Shipment not found: " + trackingNumber));

        // ── Simulate carrier API call with random failure injection ───────────
        try {
            simulateCarrierApiCall(carrierCode);

            // SUCCESS PATH
            failureCounters.put(carrierCode, 0); // reset failure counter
            shipment.setStatus(com.globaltrade.scm.common.enums.ShipmentStatus.IN_TRANSIT);
            LOGGER.log(Level.INFO,
                    "[CARRIER] Dispatch confirmed for ''{0}'' via carrier ''{1}''.",
                    new Object[]{trackingNumber, carrierCode});

        } catch (CarrierServiceUnavailableException ex) {
            // ── TRANSIENT FAILURE PATH ────────────────────────────────────────
            failureCounters.merge(carrierCode, 1, Integer::sum);

            LOGGER.log(Level.WARNING,
                    "[CARRIER] Dispatch failed for ''{0}'' via ''{1}'': {2}. "
                    + "Queuing retry (consecutive failures: {3}).",
                    new Object[]{trackingNumber, carrierCode, ex.getMessage(),
                            failureCounters.get(carrierCode)});

            // Persist retry record (rollback=false means tx continues)
            try {
                DispatchRetryRecord retryRecord = new DispatchRetryRecord(
                        trackingNumber, carrierCode,
                        shipment.getOriginCountry(),
                        shipment.getDestinationCountry(),
                        ex.getMessage());
                em.persist(retryRecord);
                em.flush(); // surface any constraint issue within this method
            } catch (Exception persistEx) {
                LOGGER.log(Level.SEVERE,
                        "[CARRIER] CRITICAL: Failed to persist retry record for ''{0}''. "
                        + "Marking transaction for rollback to prevent data loss.",
                        trackingNumber);
                // In CMT context: mark tx for rollback since we cannot guarantee
                // the retry record was written
                sessionContext.setRollbackOnly();
            }

            // Re-throw so the REST layer can return an appropriate 503 response
            throw ex;
        }
    }

    /**
     * Timer-driven retry processor for the {@code dispatch_retry_record} table.
     * Scans for PENDING records whose {@code nextRetryAt} has elapsed and
     * re-attempts carrier dispatch with exponential back-off.
     * <p>
     * Called by an external timer in the service layer —
     * the method itself does not declare a timer to maintain separation
     * of concerns between scheduling and business logic.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void processRetryQueue() {
        List<DispatchRetryRecord> pending = em
                .createNamedQuery("DispatchRetryRecord.findPending", DispatchRetryRecord.class)
                .setParameter("now", LocalDateTime.now())
                .getResultList();

        LOGGER.log(Level.INFO, "[CARRIER][RETRY] Processing {0} pending dispatch retry record(s).",
                pending.size());

        for (DispatchRetryRecord record : pending) {
            try {
                simulateCarrierApiCall(record.getCarrierCode());
                record.markSucceeded();
                failureCounters.put(record.getCarrierCode(), 0);

                LOGGER.log(Level.INFO,
                        "[CARRIER][RETRY] Retry succeeded for tracking ''{0}'' via ''{1}''.",
                        new Object[]{record.getTrackingNumber(), record.getCarrierCode()});

            } catch (CarrierServiceUnavailableException ex) {
                record.incrementAttempt(ex.getMessage());
                LOGGER.log(Level.WARNING,
                        "[CARRIER][RETRY] Retry attempt {0}/{1} failed for ''{2}'': {3}",
                        new Object[]{record.getAttemptCount(), record.getMaxAttempts(),
                                record.getTrackingNumber(), ex.getMessage()});
            }
        }
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<DispatchRetryRecord> findRetryHistory(String trackingNumber) {
        return em.createNamedQuery("DispatchRetryRecord.findByTrackingNumber", DispatchRetryRecord.class)
                .setParameter("trackingNumber", trackingNumber)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<DispatchRetryRecord> findAllRetryRecords() {
        return em.createQuery("SELECT r FROM DispatchRetryRecord r ORDER BY r.createdAt DESC", DispatchRetryRecord.class)
                .getResultList();
    }

    // ─── Carrier API simulation ───────────────────────────────────────────────

    /**
     * Simulates a carrier REST/SOAP gateway call.
     * Returns normally on success; throws {@link CarrierServiceUnavailableException}
     * to simulate a 20% transient failure rate (realistic for carrier API SLAs).
     */
    private void simulateCarrierApiCall(String carrierCode) throws CarrierServiceUnavailableException {
        Random rng = new Random();

        // Simulate network latency (50–400ms in a real system)
        // Injection point for load-testing timeout thresholds.
        int simulatedLatencyMs = 50 + rng.nextInt(350);

        // 20% simulated carrier failure rate
        if (rng.nextDouble() < 0.20) {
            int httpStatus = rng.nextBoolean() ? 503 : 504;
            throw new CarrierServiceUnavailableException(carrierCode, httpStatus,
                    "Simulated carrier gateway timeout after " + simulatedLatencyMs + "ms.");
        }

        LOGGER.log(Level.FINE,
                "[CARRIER][SIM] Successfully communicated with ''{0}'' gateway in {1}ms",
                new Object[]{carrierCode, simulatedLatencyMs});
    }
}
