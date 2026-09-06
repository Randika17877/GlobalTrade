package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class InsufficientStockException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String skuCode;

    private final int requested;

    private final int available;

    public InsufficientStockException(String skuCode, int requested, int available) {
        super(String.format(
                "Insufficient stock for SKU '%s': requested %d unit(s) but only %d available.",
                skuCode, requested, available));
        this.skuCode = skuCode;
        this.requested = requested;
        this.available = available;
    }

    public String getSkuCode() { return skuCode; }
    public int getRequested() { return requested; }
    public int getAvailable() { return available; }
}
