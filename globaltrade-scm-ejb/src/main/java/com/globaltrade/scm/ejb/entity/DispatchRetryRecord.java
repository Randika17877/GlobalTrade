package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Queued record for a carrier dispatch request that failed due to a
 * transient carrier service outage ({@code CarrierServiceUnavailableException}).
 * <p>
 * <b>Retry mechanism design:</b> Rather than blocking the caller thread
 * in a spin-retry loop (which would exhaust EJB thread pool resources
 * during a prolonged carrier outage), the system persists the failed
 * request as a {@code DispatchRetryRecord} and returns a partial-success
 * response to the caller. A separate timer callback in
 * {@code CarrierGatewayBean} scans this table on an interval and re-submits
 * outstanding records, providing jitter-aware exponential back-off via
 * the {@code attemptCount} field.
 */
@Entity
@Table(name = "dispatch_retry_record", indexes = {
        @Index(name = "idx_retry_status", columnList = "retry_status"),
        @Index(name = "idx_retry_carrier", columnList = "carrier_code")
})
@NamedQueries({
        @NamedQuery(name = "DispatchRetryRecord.findPending",
                query = "SELECT r FROM DispatchRetryRecord r WHERE r.retryStatus = 'PENDING' "
                      + "AND r.nextRetryAt <= :now ORDER BY r.nextRetryAt ASC"),
        @NamedQuery(name = "DispatchRetryRecord.findByTrackingNumber",
                query = "SELECT r FROM DispatchRetryRecord r WHERE r.trackingNumber = :trackingNumber "
                      + "ORDER BY r.createdAt DESC")
})
public class DispatchRetryRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, length = 60)
    private String trackingNumber;

    @Column(name = "carrier_code", nullable = false, length = 40)
    private String carrierCode;

    @Column(name = "origin_country", length = 80)
    private String originCountry;

    @Column(name = "destination_country", length = 80)
    private String destinationCountry;

    /** Current retry state: PENDING, SUCCEEDED, FAILED_PERMANENTLY. */
    @Column(name = "retry_status", nullable = false, length = 30)
    private String retryStatus = "PENDING";

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount = 0;

    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts = 5;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "next_retry_at")
    private LocalDateTime nextRetryAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    protected DispatchRetryRecord() {}

    public DispatchRetryRecord(String trackingNumber, String carrierCode,
                                String originCountry, String destinationCountry,
                                String initialError) {
        this.trackingNumber = trackingNumber;
        this.carrierCode = carrierCode;
        this.originCountry = originCountry;
        this.destinationCountry = destinationCountry;
        this.lastError = initialError;
        this.createdAt = LocalDateTime.now();
        // First retry after 2 minutes
        this.nextRetryAt = LocalDateTime.now().plusMinutes(2);
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getCarrierCode() { return carrierCode; }
    public String getOriginCountry() { return originCountry; }
    public String getDestinationCountry() { return destinationCountry; }
    public String getRetryStatus() { return retryStatus; }
    public int getAttemptCount() { return attemptCount; }
    public int getMaxAttempts() { return maxAttempts; }
    public String getLastError() { return lastError; }
    public LocalDateTime getNextRetryAt() { return nextRetryAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }

    // ── Mutators used by the retry loop ───────────────────────────────────────

    public void incrementAttempt(String errorMessage) {
        this.attemptCount++;
        this.lastError = errorMessage;
        // Exponential back-off: 2^attempt minutes, capped at 60 min
        long backoffMinutes = Math.min((long) Math.pow(2, attemptCount), 60L);
        this.nextRetryAt = LocalDateTime.now().plusMinutes(backoffMinutes);
        if (this.attemptCount >= this.maxAttempts) {
            this.retryStatus = "FAILED_PERMANENTLY";
            this.resolvedAt = LocalDateTime.now();
        }
    }

    public void markSucceeded() {
        this.retryStatus = "SUCCEEDED";
        this.resolvedAt = LocalDateTime.now();
    }
}
