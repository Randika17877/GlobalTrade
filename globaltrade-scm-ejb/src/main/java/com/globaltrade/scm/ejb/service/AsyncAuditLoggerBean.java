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

/**
 * <b>Asynchronous persistent audit logging bean.</b>
 * <p>
 * Every audit record written by {@link LogisticsAuditInterceptor} (or any
 * other caller) is routed through this bean rather than persisted directly
 * inside the interceptor's thread. This decoupling is architecturally
 * significant:
 * <ul>
 *   <li><b>Performance:</b> A JPA {@code persist()} + {@code flush()} cycle
 *       involves a database round-trip. Executing it synchronously inside an
 *       interceptor would add that latency to <em>every</em> business-method
 *       call. {@code @Asynchronous} lets the container dispatch the write to
 *       a worker thread from its managed thread pool, so the business-method
 *       caller gets its response immediately.</li>
 *   <li><b>Transaction isolation:</b> The audit write runs in its own
 *       {@code REQUIRES_NEW} transaction. This means that if the outer
 *       business transaction rolls back (e.g. due to
 *       {@code InsufficientStockException}), the audit record is still
 *       committed — exactly what a compliance regulator would expect; the
 *       failed attempt should remain in the audit trail.</li>
 *   <li><b>Fault tolerance:</b> If the audit write itself fails (network
 *       partition, disk full), the exception surfaces only as a logged
 *       warning in the audit thread; it cannot propagate back to the
 *       business-method caller because {@code @Asynchronous} methods return
 *       a {@code Future}/void and the container does not re-throw on the
 *       caller's thread.</li>
 * </ul>
 */
@Stateless
public class AsyncAuditLoggerBean {

    private static final Logger LOGGER = Logger.getLogger(AsyncAuditLoggerBean.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    /**
     * Persists one audit event in a dedicated transaction, asynchronously.
     * <p>
     * {@code REQUIRES_NEW} is intentional: the audit write must commit even
     * when the surrounding business transaction is marked for rollback.
     *
     * @param principalName       Caller identity from {@code SessionContext}.
     * @param userRole            Effective role at time of invocation.
     * @param actionName          Bean.method string, e.g. "ShipmentServiceBean.dispatchShipment".
     * @param targetEntity        Logical target identifier (tracking number, etc.) — may be null.
     * @param executionDurationMs Wall-clock execution time measured by the interceptor.
     * @param complianceStatus    Outcome classification for compliance reporting.
     * @param errorDetail         Optional error message; null for successful invocations.
     */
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
            // No explicit flush needed: REQUIRES_NEW transaction commit handles it.
        } catch (Exception ex) {
            // Audit failures must never propagate to callers — only log them.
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

    /**
     * Query compliance violations since a given timestamp.
     * Used by the web Audit Log dashboard panel.
     *
     * @param since Lower bound timestamp for the query window.
     * @return List of audit records with {@code COMPLIANCE_VIOLATION} status.
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<AuditLog> findRecentViolations(LocalDateTime since) {
        return em.createNamedQuery("AuditLog.findRecentViolations", AuditLog.class)
                .setParameter("since", since)
                .getResultList();
    }

    /**
     * Query all audit records for a given principal.
     * Supports GDPR "right of access" audit queries by user identity.
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<AuditLog> findByPrincipal(String principalName) {
        return em.createNamedQuery("AuditLog.findByPrincipal", AuditLog.class)
                .setParameter("principalName", principalName)
                .getResultList();
    }
}
