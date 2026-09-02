package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "supply_chain_alert", indexes = {
        @Index(name = "idx_alert_type", columnList = "alert_type"),
        @Index(name = "idx_alert_acknowledged", columnList = "acknowledged")
})
@NamedQueries({
        @NamedQuery(name = "SupplyChainAlert.findOpenAlerts",
                query = "SELECT a FROM SupplyChainAlert a WHERE a.acknowledged = false ORDER BY a.createdAt DESC"),
        @NamedQuery(name = "SupplyChainAlert.findAllAlerts",
                query = "SELECT a FROM SupplyChainAlert a ORDER BY a.createdAt DESC")
})
public class SupplyChainAlert implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alert_type", nullable = false, length = 40)
    private String alertType; // DELAY, LOW_STOCK, VENDOR_PERFORMANCE, CUSTOMS

    @Column(nullable = false, length = 20)
    private String severity; // INFO, WARNING, CRITICAL

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "reference_id", length = 100)
    private String referenceId;

    @Column(nullable = false)
    private boolean acknowledged = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public SupplyChainAlert() {
    }

    public SupplyChainAlert(String alertType, String severity, String message, String referenceId) {
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.referenceId = referenceId;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void setAcknowledged(boolean acknowledged) {
        this.acknowledged = acknowledged;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
