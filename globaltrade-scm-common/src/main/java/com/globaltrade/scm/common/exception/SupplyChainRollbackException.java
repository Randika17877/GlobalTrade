package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

/**
 * Unchecked exception representing a <b>critical, non-recoverable</b>
 * supply chain failure - e.g. inventory data corruption detected mid
 * transaction, or a customs record that fails an integrity check during
 * order processing.
 * <p>
 * By default an unchecked exception thrown from a bean method is treated
 * by the EJB container as a <b>system exception</b>: it is wrapped in an
 * {@link jakarta.ejb.EJBException}, the transaction is always rolled
 * back, and the instance is typically discarded. Marking this class with
 * {@code @ApplicationException(rollback = true)} deliberately opts it
 * <b>out</b> of that default system-exception handling: the container
 * still rolls back the transaction (as intended for this failure class)
 * but propagates the original exception type to the caller instead of an
 * {@code EJBException}, and the bean instance is not discarded. This lets
 * {@code TransactionalOrderProcessorBean} catch and react to the precise
 * failure without needing to unwrap container exceptions.
 */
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
