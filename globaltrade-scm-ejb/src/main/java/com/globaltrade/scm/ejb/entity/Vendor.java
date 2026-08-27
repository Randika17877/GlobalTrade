package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A supplier / carrier participating in the GlobalTrade supply chain.
 * {@code performanceScore} is recalculated periodically by
 * {@code InventoryReplenishTimerBean} and read by
 * {@code VendorValidationInterceptor} to gate access to sensitive
 * operations.
 */
@Entity
@Table(name = "vendor", indexes = {
        @Index(name = "idx_vendor_country", columnList = "country")
})
@NamedQueries({
        @NamedQuery(name = "Vendor.findActive",
                query = "SELECT v FROM Vendor v WHERE v.active = true ORDER BY v.performanceScore DESC"),
        @NamedQuery(name = "Vendor.findByName",
                query = "SELECT v FROM Vendor v WHERE v.name = :name")
})
public class Vendor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "contact_email", length = 150)
    private String contactEmail;

    @Column(length = 80)
    private String country;

    /** Rolling performance score in [0, 100], maintained by the timer service. */
    @Column(name = "performance_score")
    private double performanceScore = 100.0;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "last_evaluated")
    private LocalDateTime lastEvaluated;

    /** Optimistic lock - protects concurrent performance-score updates from the timer service. */
    @Version
    @Column(name = "version_no")
    private long versionNo;

    @OneToMany(mappedBy = "vendor", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    private List<Shipment> shipments = new ArrayList<>();

    public Vendor() {
    }

    public Vendor(String name, String contactEmail, String country) {
        this.name = name;
        this.contactEmail = contactEmail;
        this.country = country;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public double getPerformanceScore() {
        return performanceScore;
    }

    public void setPerformanceScore(double performanceScore) {
        this.performanceScore = performanceScore;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getLastEvaluated() {
        return lastEvaluated;
    }

    public void setLastEvaluated(LocalDateTime lastEvaluated) {
        this.lastEvaluated = lastEvaluated;
    }

    public long getVersionNo() {
        return versionNo;
    }

    public List<Shipment> getShipments() {
        return shipments;
    }
}
