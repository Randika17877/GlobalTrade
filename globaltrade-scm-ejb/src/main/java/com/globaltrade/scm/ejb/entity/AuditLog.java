package com.globaltrade.scm.ejb.entity;

import com.globaltrade.scm.common.enums.ComplianceStatus;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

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

    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime eventTimestamp;

    @Column(name = "principal_name", nullable = false, length = 150)
    private String principalName;

    @Column(name = "user_role", length = 60)
    private String userRole;

    @Column(name = "action_name", nullable = false, length = 200)
    private String actionName;

    @Column(name = "target_entity", length = 200)
    private String targetEntity;

    @Column(name = "execution_duration_ms")
    private Long executionDurationMs;

    @Enumerated(EnumType.STRING)
    @Column(name = "compliance_status", nullable = false, length = 30)
    private ComplianceStatus complianceStatus;

    @Column(name = "error_detail", length = 1000)
    private String errorDetail;

    protected AuditLog() {

    }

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
