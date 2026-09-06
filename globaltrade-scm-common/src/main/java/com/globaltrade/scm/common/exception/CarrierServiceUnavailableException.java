package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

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
