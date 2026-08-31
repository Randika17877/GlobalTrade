package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

/**
 * Thrown by {@code CarrierGatewayBean} when an external carrier API
 * (simulated Maersk, FedEx, DHL) is unreachable or returns a failure
 * response after the retry threshold has been exceeded.
 * <p>
 * <b>Rollback strategy:</b> {@code rollback = false} is intentional here.
 * Unlike {@link InsufficientStockException}, a carrier network outage is
 * a <em>transient infrastructure failure</em>, not a data integrity problem.
 * The caller may choose to persist a {@code DispatchRetryRecord} to the
 * retry queue so the timer service can re-attempt later. Rolling back that
 * persistent record would defeat the retry mechanism.
 * <p>
 * The caller therefore controls rollback explicitly:
 * <ul>
 *   <li>If the retry record was persisted successfully &rarr; commit;</li>
 *   <li>If even the retry-queue write fails &rarr; let the caller call
 *       {@code utx.rollback()} in a BMT context, or rely on
 *       {@code EJBContext.setRollbackOnly()} in a CMT context.</li>
 * </ul>
 */
@ApplicationException(rollback = false)
public class CarrierServiceUnavailableException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String carrierCode;
    private final int httpStatusCode;

    public CarrierServiceUnavailableException(String carrierCode, int httpStatusCode, String message) {
        super(String.format("Carrier '%s' gateway unavailable (HTTP %d): %s",
                carrierCode, httpStatusCode, message));
        this.carrierCode = carrierCode;
        this.httpStatusCode = httpStatusCode;
    }

    public CarrierServiceUnavailableException(String carrierCode, String message, Throwable cause) {
        super(String.format("Carrier '%s' gateway error: %s", carrierCode, message), cause);
        this.carrierCode = carrierCode;
        this.httpStatusCode = -1;
    }

    public String getCarrierCode() { return carrierCode; }
    public int getHttpStatusCode() { return httpStatusCode; }
}
