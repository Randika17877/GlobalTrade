package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

/**
 * Checked <b>application exception</b> for recoverable, expected business
 * faults in the supply chain domain (e.g. a shipment tracking number that
 * does not exist, a vendor that fails validation, a customs document that
 * is incomplete).
 * <p>
 * Because this is annotated with {@code @ApplicationException(rollback = false)},
 * the EJB container:
 * <ul>
 *   <li>propagates it to the caller <b>unchanged</b> (it is never wrapped
 *       in an {@link jakarta.ejb.EJBException}), and</li>
 *   <li>does <b>not</b> mark the current container-managed transaction for
 *       rollback, since the failure is a business-rule violation rather
 *       than a system-level failure - the caller is expected to handle it
 *       and the surrounding transaction (e.g. an audit log write) should
 *       still commit.</li>
 * </ul>
 * This mirrors the assignment's emphasis on distinguishing application vs.
 * system exceptions: this class represents the "application exception"
 * side of that analysis.
 */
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
