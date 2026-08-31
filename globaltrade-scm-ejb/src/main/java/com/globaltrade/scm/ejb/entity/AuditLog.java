package com.globaltrade.scm.ejb.entity;

import com.globaltrade.scm.common.enums.ComplianceStatus;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Persistent audit log entry capturing every EJB business method invocation
 * across the GlobalTrade SCM system.
 * <p>
 * <b>Design rationale:</b>
 * <ul>
 *   <li>Persisting audit records to a dedicated relational table (rather
 *       than only writing to {@code java.util.logging}) enables retrospective
 *       compliance queries (e.g. "show me all COMPLIANCE_VIOLATION events
 *       raised by principal X in the last 30 days") that are required for
 *       international trade audits and GDPR access-log mandates.</li>
 *   <li>The table is intentionally <em>append-only</em>: no audit record
 *       should ever be updated or deleted by the application layer, which
 *       is why there are no setter methods for immutable fields such as
 *       {@code timestamp} and {@code principalName}.</li>
 *   <li>The {@code executionDurationMs} field gives operations teams the
 *       data needed to detect performance regressions without a full APM
 *       agent, complementing the console-level timing log lines written by
 *       {@code LogisticsAuditInterceptor}.</li>
 * </ul>
 */
@Entity
@Table(name = "audit_log", indexes = {
        @Index(name = "idx_audit_principal", columnList = "principal_name"),
        @Index(name = "idx_audit_timestamp", columnList = "event_timestamp"),
        @Index(name = "idx_audit_compliance", columnList = "compliance_status")
})
@NamedQueries({
        @NamedQuery(name = "AuditLog.findByPrincipal",
                query = "SELECT a FROM AuditLog a WHERE a.principalName = :principalName ORDER BY a.eventTimestamp DESC"),
        @NamedQuery(name = "AuditLog.findByComplianceStatus",
                query = "SELECT a FROM AuditLog a WHERE a.complianceStatus = :status ORDER BY a.eventTimestamp DESC"),
        @NamedQuery(name = "AuditLog.findRecentViolations",
                query = "SELECT a FROM AuditLog a WHERE a.complianceStatus = 'COMPLIANCE_VIOLATION' "
                      + "AND a.eventTimestamp >= :since ORDER BY a.eventTimestamp DESC")
})
public class AuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ISO-8601 timestamp at the moment the EJB method was invoked. */
    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime eventTimestamp;

    /** Jakarta EE {@code CallerPrincipal} name, or "anonymous" / "system". */
    @Column(name = "principal_name", nullable = false, length = 150)
    private String principalName;

    /** Effective user role at time of invocation (from session or caller context). */
    @Column(name = "user_role", length = 60)
    private String userRole;

    /** Fully-qualified bean + method name, e.g. {@code ShipmentServiceBean.dispatchShipment}. */
    @Column(name = "action_name", nullable = false, length = 200)
    private String actionName;

    /**
     * Logical business entity targeted by the action, e.g. a tracking number
     * or declaration number. May be {@code null} for operations with no
     * single identifiable target.
     */
    @Column(name = "target_entity", length = 200)
    private String targetEntity;

    /** Wall-clock execution time in milliseconds, including interceptor overhead. */
    @Column(name = "execution_duration_ms")
    private Long executionDurationMs;

    /**
     * Trade compliance outcome for this invocation. Used by audit queries
     * to produce compliance reports.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "compliance_status", nullable = false, length = 30)
    private ComplianceStatus complianceStatus;

    /** Optional error message populated when complianceStatus != SUCCESS. */
    @Column(name = "error_detail", length = 1000)
    private String errorDetail;

    protected AuditLog() {
        // JPA no-arg constructor
    }

    /**
     * Full constructor used by {@code AsyncAuditLoggerBean} to create
     * complete, immutable audit records in a single statement.
     */
    public AuditLog(LocalDateTime eventTimestamp,
                    String principalName,
                    String userRole,
                    String actionName,
                    String targetEntity,
                    Long executionDurationMs,
                    ComplianceStatus complianceStatus,
                    String errorDetail) {
        this.eventTimestamp = eventTimestamp;
        this.principalName = principalName;
        this.userRole = userRole;
        this.actionName = actionName;
        this.targetEntity = targetEntity;
        this.executionDurationMs = executionDurationMs;
        this.complianceStatus = complianceStatus;
        this.errorDetail = errorDetail;
    }

    // ── Read-only getters only (no setters for immutable fields) ─────────────

    public Long getId() { return id; }
    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public String getPrincipalName() { return principalName; }
    public String getUserRole() { return userRole; }
    public String getActionName() { return actionName; }
    public String getTargetEntity() { return targetEntity; }
    public Long getExecutionDurationMs() { return executionDurationMs; }
    public ComplianceStatus getComplianceStatus() { return complianceStatus; }
    public String getErrorDetail() { return errorDetail; }
}
