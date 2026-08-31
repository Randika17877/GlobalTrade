package com.globaltrade.scm.common.exception;

import jakarta.ejb.ApplicationException;

/**
 * Thrown by {@code InventoryServiceBean} when a shipment reservation
 * requests more stock than is currently available in a warehouse.
 * <p>
 * <b>Why {@code @ApplicationException(rollback = true)}:</b>
 * <ul>
 *   <li>As an <em>application exception</em> (not a system exception), the
 *       Jakarta EE container would normally <em>not</em> roll back the
 *       active transaction automatically when this exception propagates
 *       out of an EJB method.</li>
 *   <li>However, a stock reservation failure <em>must</em> roll back the
 *       transaction because the partial state change (e.g. the shipment
 *       entity already written but inventory not yet decremented) would
 *       leave the database in an inconsistent state that violates the
 *       supply chain's stock integrity invariant.</li>
 *   <li>Setting {@code rollback = true} instructs the container to mark
 *       the transaction for rollback whenever this exception escapes a
 *       bean method boundary, giving us the safety of a system exception's
 *       rollback behaviour while still allowing callers to catch and log
 *       a meaningful, typed exception rather than receiving an opaque
 *       {@code EJBException}.</li>
 * </ul>
 */
@ApplicationException(rollback = true)
public class InsufficientStockException extends Exception {

    private static final long serialVersionUID = 1L;

    /** SKU code of the item that had insufficient stock. */
    private final String skuCode;

    /** Quantity that was requested. */
    private final int requested;

    /** Quantity actually available at the time of the request. */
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
