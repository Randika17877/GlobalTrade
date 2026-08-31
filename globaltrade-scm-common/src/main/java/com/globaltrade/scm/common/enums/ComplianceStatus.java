package com.globaltrade.scm.common.enums;

/**
 * Compliance outcome of a recorded EJB method execution, persisted in
 * the {@code audit_log} table by {@code AsyncAuditLoggerBean}.
 * <p>
 * Differentiating compliance outcomes in the audit trail supports
 * international trade auditors who need to quickly identify invocations
 * that resulted in a business violation (e.g., data access by an
 * unauthorised principal) versus ordinary system errors.
 */
public enum ComplianceStatus {

    /** Method completed without exception - all preconditions satisfied. */
    SUCCESS,

    /**
     * Method threw a system-level exception (e.g. JPA constraint violation,
     * EJB container error) that is not itself a compliance breach.
     */
    SYSTEM_ERROR,

    /**
     * Method was rejected by a validation interceptor or security check
     * (e.g. {@code VendorValidationInterceptor}, {@code @RolesAllowed}).
     * Indicates a compliance or policy breach that must be flagged.
     */
    COMPLIANCE_VIOLATION,

    /**
     * Method succeeded but a non-fatal compliance warning was raised
     * (e.g., vendor performance score is near the minimum threshold).
     */
    WARNING
}
