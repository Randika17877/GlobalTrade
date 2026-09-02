package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.ejb.entity.SupplyChainAlert;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.logging.Logger;

@Stateless
public class AlertServiceBean {

    private static final Logger LOGGER = Logger.getLogger(AlertServiceBean.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public SupplyChainAlert raiseAlert(String type, String severity, String message, String refId) {
        SupplyChainAlert alert = new SupplyChainAlert(type, severity, message, refId);
        em.persist(alert);
        em.flush();
        LOGGER.info(String.format("[ALERT-RAISED] Type: %s, Severity: %s - %s (Ref: %s)", type, severity, message, refId));
        return alert;
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<SupplyChainAlert> findOpenAlerts() {
        return em.createNamedQuery("SupplyChainAlert.findOpenAlerts", SupplyChainAlert.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<SupplyChainAlert> findAllAlerts() {
        return em.createNamedQuery("SupplyChainAlert.findAllAlerts", SupplyChainAlert.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void acknowledgeAlert(Long alertId) {
        SupplyChainAlert alert = em.find(SupplyChainAlert.class, alertId);
        if (alert != null) {
            alert.setAcknowledged(true);
            em.merge(alert);
        }
    }
}
