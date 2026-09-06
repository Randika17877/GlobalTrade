package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.enums.ComplianceStatus;
import com.globaltrade.scm.ejb.entity.AuditLog;

import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class AsyncAuditLoggerBean {

    private static final Logger LOGGER = Logger.getLogger(AsyncAuditLoggerBean.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Asynchronous
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void persistAuditEvent(String principalName,
                                   String userRole,
                                   String actionName,
                                   String targetEntity,
                                   Long executionDurationMs,
                                   ComplianceStatus complianceStatus,
                                   String errorDetail) {
        try {
            AuditLog entry = new AuditLog(
                    LocalDateTime.now(),
                    principalName,
                    userRole,
                    actionName,
                    targetEntity,
                    executionDurationMs,
                    complianceStatus,
                    errorDetail
            );
            em.persist(entry);

        } catch (Exception ex) {

            LOGGER.log(Level.SEVERE,
                    "[AUDIT-WRITER] Failed to persist audit record for action [{0}] by [{1}]: {2}",
                    new Object[]{actionName, principalName, ex.getMessage()});
        }
    }

    @Asynchronous
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void logAsync(String actionName, String principalName, String userRole, String status, String errorDetail, Long executionDurationMs) {
        ComplianceStatus cStatus = "SUCCESS".equalsIgnoreCase(status) ? ComplianceStatus.SUCCESS : ComplianceStatus.COMPLIANCE_VIOLATION;
        persistAuditEvent(principalName, userRole, actionName, null, executionDurationMs, cStatus, errorDetail);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<AuditLog> findRecentViolations(LocalDateTime since) {
        return em.createNamedQuery("AuditLog.findRecentViolations", AuditLog.class)
                .setParameter("since", since)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<AuditLog> findByPrincipal(String principalName) {
        return em.createNamedQuery("AuditLog.findByPrincipal", AuditLog.class)
                .setParameter("principalName", principalName)
                .getResultList();
    }
}
