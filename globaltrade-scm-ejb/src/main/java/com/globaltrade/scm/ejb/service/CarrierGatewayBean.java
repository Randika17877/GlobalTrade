package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.CarrierServiceUnavailableException;
import com.globaltrade.scm.common.exception.WeatherDisruptionException;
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

@Stateless
@Interceptors(LogisticsAuditInterceptor.class)
public class CarrierGatewayBean {

    private static final Logger LOGGER = Logger.getLogger(CarrierGatewayBean.class.getName());
    private static final int MAX_CONSECUTIVE_FAILURES = 3;

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    @EJB
    private AsyncAuditLoggerBean auditLogger;

    private final java.util.concurrent.ConcurrentHashMap<String, Integer> failureCounters =
            new java.util.concurrent.ConcurrentHashMap<>();

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    @RolesAllowed({"LOGISTICS_COORDINATOR", "SYSTEM_ADMIN"})
    public void dispatchViaCarrier(String trackingNumber, String carrierCode)
            throws CarrierServiceUnavailableException, WeatherDisruptionException {

        int consecutiveFailures = failureCounters.getOrDefault(carrierCode, 0);
        if (consecutiveFailures >= MAX_CONSECUTIVE_FAILURES) {
            LOGGER.log(Level.SEVERE,
                    "[CARRIER][CIRCUIT-OPEN] Carrier ''{0}'' circuit breaker OPEN. Upstream failures: {1}. Rejecting dispatch for ''{2}''.",
                    new Object[]{carrierCode, consecutiveFailures, trackingNumber});
            throw new CarrierServiceUnavailableException(carrierCode, 503,
                    "Circuit breaker open after " + consecutiveFailures + " consecutive failures.");
        }

        Shipment shipment = em.createNamedQuery("Shipment.findByTrackingNumber", Shipment.class)
                .setParameter("trackingNumber", trackingNumber)
                .getResultStream()
                .findFirst()
                .orElseThrow(() -> new EJBException("Shipment not found: " + trackingNumber));

        try {
            callCarrierWithoutTransaction(carrierCode);

            failureCounters.put(carrierCode, 0);
            shipment.setStatus(ShipmentStatus.IN_TRANSIT);
            LOGGER.log(Level.INFO, "[CARRIER] Dispatch confirmed for ''{0}'' via carrier ''{1}''.",
                    new Object[]{trackingNumber, carrierCode});

        } catch (WeatherDisruptionException wx) {
            shipment.setStatus(ShipmentStatus.DELAYED);
            DispatchRetryRecord retryRecord = new DispatchRetryRecord(
                    trackingNumber, carrierCode, shipment.getOriginCountry(), shipment.getDestinationCountry(),
                    "WEATHER: " + wx.getMessage());
            em.persist(retryRecord);
            em.flush();
            LOGGER.log(Level.WARNING, "[CARRIER] Weather disruption for ''{0}'': {1}. Shipment delayed and retry queued.",
                    new Object[]{trackingNumber, wx.getMessage()});
            throw wx;

        } catch (CarrierServiceUnavailableException ex) {
            failureCounters.merge(carrierCode, 1, Integer::sum);
            LOGGER.log(Level.WARNING, "[CARRIER] Dispatch failed for ''{0}'' via ''{1}'': {2}. Queuing retry.",
                    new Object[]{trackingNumber, carrierCode, ex.getMessage()});

            try {
                DispatchRetryRecord retryRecord = new DispatchRetryRecord(
                        trackingNumber, carrierCode, shipment.getOriginCountry(), shipment.getDestinationCountry(), ex.getMessage());
                em.persist(retryRecord);
                em.flush();
            } catch (Exception persistEx) {
                sessionContext.setRollbackOnly();
            }
            throw ex;
        }
    }

    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public void callCarrierWithoutTransaction(String carrierCode) throws CarrierServiceUnavailableException, WeatherDisruptionException {
        simulateCarrierApiCall(carrierCode);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void processRetryQueue() {
        List<DispatchRetryRecord> pending = em
                .createNamedQuery("DispatchRetryRecord.findPending", DispatchRetryRecord.class)
                .setParameter("now", LocalDateTime.now())
                .getResultList();

        LOGGER.log(Level.INFO, "[CARRIER][RETRY] Processing {0} pending dispatch retry record(s).", pending.size());

        for (DispatchRetryRecord record : pending) {
            try {
                callCarrierWithoutTransaction(record.getCarrierCode());
                record.markSucceeded();
                failureCounters.put(record.getCarrierCode(), 0);
            } catch (Exception ex) {
                record.incrementAttempt(ex.getMessage());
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

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public DispatchRetryRecord createManualRetryRecord(String trackingNumber, String carrierCode, String originCountry, String destinationCountry, String lastError) {
        DispatchRetryRecord retryRecord = new DispatchRetryRecord(trackingNumber, carrierCode, originCountry, destinationCountry, lastError);
        em.persist(retryRecord);
        em.flush();
        return retryRecord;
    }

    private void simulateCarrierApiCall(String carrierCode) throws CarrierServiceUnavailableException, WeatherDisruptionException {
        Random rng = new Random();
        int simulatedLatencyMs = 50 + rng.nextInt(350);

        double roll = rng.nextDouble();
        if (roll < 0.10) {
            throw new WeatherDisruptionException("Typhoon Region B", "Severe weather advisory in typhoon zone - transport delayed.");
        } else if (roll < 0.25) {
            int httpStatus = rng.nextBoolean() ? 503 : 504;
            throw new CarrierServiceUnavailableException(carrierCode, httpStatus,
                    "Simulated carrier gateway timeout after " + simulatedLatencyMs + "ms.");
        }

        LOGGER.log(Level.FINE, "[CARRIER][SIM] Successfully communicated with ''{0}'' gateway in {1}ms",
                new Object[]{carrierCode, simulatedLatencyMs});
    }
}
