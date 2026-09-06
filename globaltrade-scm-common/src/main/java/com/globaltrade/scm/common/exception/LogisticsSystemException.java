package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class LogisticsSystemException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public LogisticsSystemException(String message) {
        super(message);
        this.errorCode = "LOGISTICS_ERROR";
    }

    public LogisticsSystemException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public LogisticsSystemException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
