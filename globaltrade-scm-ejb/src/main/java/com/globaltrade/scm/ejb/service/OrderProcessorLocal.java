package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.exception.SupplyChainRollbackException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import jakarta.ejb.Local;

/**
 * Local interface for {@link TransactionalOrderProcessorBean}. Kept
 * local-only: order processing spans a bean-managed transaction boundary
 * that touches multiple entities in one unit of work, and is only ever
 * invoked from within the same application (never a remote client),
 * so a remote interface would add marshalling overhead with no benefit.
 */
@Local
public interface OrderProcessorLocal {

    /**
     * Processes a logistics order end-to-end: persists the shipment and
     * its customs declaration as a single atomic unit of work.
     *
     * @throws SupplyChainRollbackException if any part of the order
     *         fails an integrity check; the whole unit of work is rolled
     *         back.
     */
    Long processOrder(Shipment shipment, CustomsRecord customsRecord) throws SupplyChainRollbackException;
}
