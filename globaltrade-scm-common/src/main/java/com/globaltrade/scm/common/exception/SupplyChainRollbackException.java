package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class SupplyChainRollbackException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String failureCategory;

    public SupplyChainRollbackException(String failureCategory, String message) {
        super(message);
        this.failureCategory = failureCategory;
    }

    public SupplyChainRollbackException(String failureCategory, String message, Throwable cause) {
        super(message, cause);
        this.failureCategory = failureCategory;
    }

    public String getFailureCategory() {
        return failureCategory;
    }

    public String getErrorCode() {
        return failureCategory;
    }
}
