package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.exception.SupplyChainRollbackException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.interceptor.LogisticsAuditInterceptor;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionManagement;
import jakarta.ejb.TransactionManagementType;
import jakarta.interceptor.Interceptors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.UserTransaction;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Demonstrates <b>bean-managed transactions (BMT)</b> as the deliberate
 * counterpoint to the CMT approach used in {@link ShipmentServiceBean}.
 * <p>
 * BMT is chosen here - rather than the CMT default used elsewhere -
 * because order processing needs explicit, fine-grained control over
 * the transaction boundary: the shipment and its customs record must be
 * persisted as a single atomic unit, but a validation step (checking the
 * customs declaration number is well-formed) is deliberately performed
 * <b>before</b> the transaction is even started, so that a malformed
 * request never has to pay the cost of beginning/committing a
 * transaction it was always going to reject.
 * <p>
 * Trade-off analysis: BMT gives this precision, but pushes the
 * responsibility for correct begin/commit/rollback pairing (including on
 * every exception path) onto the developer - CMT's declarative
 * {@code @TransactionAttribute} is safer by default and is therefore
 * still preferred for {@code ShipmentServiceBean}, which has no similar
 * pre-transaction validation requirement.
 */
@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
@Interceptors(LogisticsAuditInterceptor.class)
public class TransactionalOrderProcessorBean implements OrderProcessorLocal {

    private static final Logger LOGGER = Logger.getLogger(TransactionalOrderProcessorBean.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Resource
    private SessionContext sessionContext;

    @Override
    public Long processOrder(Shipment shipment, CustomsRecord customsRecord) throws SupplyChainRollbackException {
        // Pre-transaction validation - deliberately outside the transaction boundary (see class Javadoc).
        validateOrder(shipment, customsRecord);

        UserTransaction utx = sessionContext.getUserTransaction();
        try {
            utx.begin();

            if (shipment.getVendor() != null) {
                Vendor v = shipment.getVendor();
                try {
                    Vendor managedVendor = em.createNamedQuery("Vendor.findByName", Vendor.class)
                            .setParameter("name", v.getName())
                            .getSingleResult();
                    shipment.setVendor(managedVendor);
                } catch (jakarta.persistence.NoResultException nre) {
                    v.setActive(true);
                    v.setPerformanceScore(100.0);
                    em.persist(v);
                    shipment.setVendor(v);
                }
            }

            em.persist(shipment);
            if (customsRecord != null) {
                customsRecord.setShipment(shipment);
                shipment.setCustomsRecord(customsRecord);
                em.persist(customsRecord);
            }
            em.flush();

            utx.commit();
            LOGGER.log(Level.INFO, "Order processed and committed for shipment ''{0}''",
                    shipment.getTrackingNumber());
            return shipment.getId();

        } catch (Exception ex) {
            safeRollback(utx);
            throw new SupplyChainRollbackException("ORDER_PROCESSING_FAILURE",
                    "Failed to process order for shipment '" + shipment.getTrackingNumber() + "': " + ex.getMessage(),
                    ex);
        }
    }

    private void validateOrder(Shipment shipment, CustomsRecord customsRecord) throws SupplyChainRollbackException {
        if (shipment == null || shipment.getTrackingNumber() == null || shipment.getTrackingNumber().isBlank()) {
            throw new SupplyChainRollbackException("INVALID_SHIPMENT_DATA",
                    "Shipment must have a non-blank tracking number.");
        }
        if (customsRecord != null
                && (customsRecord.getDeclarationNumber() == null || customsRecord.getDeclarationNumber().isBlank())) {
            throw new SupplyChainRollbackException("INVALID_CUSTOMS_DATA",
                    "Customs record must have a non-blank declaration number.");
        }
    }

    private void safeRollback(UserTransaction utx) {
        try {
            if (utx.getStatus() != jakarta.transaction.Status.STATUS_NO_TRANSACTION) {
                utx.rollback();
                LOGGER.log(Level.WARNING, "Order processing transaction rolled back.");
            }
        } catch (Exception rollbackEx) {
            // Rolling back is a best-effort recovery step; a failure here must not
            // mask the original failure that triggered the rollback.
            LOGGER.log(Level.SEVERE, "Failed to roll back order-processing transaction cleanly.", rollbackEx);
        }
    }
}
