package com.globaltrade.scm.common.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Snapshot of an audit trail entry produced by
 * {@code LogisticsAuditInterceptor}. Used to surface compliance-relevant
 * activity (who touched what business method, and when) to customs
 * officials and system administrators via the REST API.
 */
public class VendorAuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long auditId;
    private String vendorName;
    private String invokedMethod;
    private String invokingPrincipal;
    private LocalDateTime timestamp;
    private String outcome;
    private long executionTimeMillis;

    public VendorAuditDTO() {
    }

    public VendorAuditDTO(Long auditId, String vendorName, String invokedMethod, String invokingPrincipal,
                           LocalDateTime timestamp, String outcome, long executionTimeMillis) {
        this.auditId = auditId;
        this.vendorName = vendorName;
        this.invokedMethod = invokedMethod;
        this.invokingPrincipal = invokingPrincipal;
        this.timestamp = timestamp;
        this.outcome = outcome;
        this.executionTimeMillis = executionTimeMillis;
    }

    public Long getAuditId() {
        return auditId;
    }

    public void setAuditId(Long auditId) {
        this.auditId = auditId;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getInvokedMethod() {
        return invokedMethod;
    }

    public void setInvokedMethod(String invokedMethod) {
        this.invokedMethod = invokedMethod;
    }

    public String getInvokingPrincipal() {
        return invokingPrincipal;
    }

    public void setInvokingPrincipal(String invokingPrincipal) {
        this.invokingPrincipal = invokingPrincipal;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public long getExecutionTimeMillis() {
        return executionTimeMillis;
    }

    public void setExecutionTimeMillis(long executionTimeMillis) {
        this.executionTimeMillis = executionTimeMillis;
    }
}
