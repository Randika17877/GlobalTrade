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

            LOGGER.log(Level.SEVERE, "Failed to roll back order-processing transaction cleanly.", rollbackEx);
        }
    }
}
