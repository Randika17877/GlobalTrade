package com.globaltrade.scm.ejb.entity;

import com.globaltrade.scm.common.enums.ShipmentStatus;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Core aggregate of the supply chain domain. A shipment moves through the
 * {@link ShipmentStatus} lifecycle driven by
 * {@code ShipmentTrackingTimerBean}, is linked to the {@link Vendor}
 * fulfilling it, and carries an optional {@link CustomsRecord} once it
 * crosses a border.
 */
@Entity
@Table(name = "shipment", indexes = {
        @Index(name = "idx_shipment_tracking", columnList = "trackingNumber", unique = true),
        @Index(name = "idx_shipment_status", columnList = "status")
})
@NamedQueries({
        @NamedQuery(name = "Shipment.findByTrackingNumber",
                query = "SELECT s FROM Shipment s WHERE s.trackingNumber = :trackingNumber"),
        @NamedQuery(name = "Shipment.findByStatus",
                query = "SELECT s FROM Shipment s WHERE s.status = :status"),
        @NamedQuery(name = "Shipment.findOverdue",
                query = "SELECT s FROM Shipment s WHERE s.estimatedDelivery < :now " +
                        "AND s.status NOT IN (com.globaltrade.scm.common.enums.ShipmentStatus.DELIVERED, " +
                        "com.globaltrade.scm.common.enums.ShipmentStatus.CANCELLED)"),
        @NamedQuery(name = "Shipment.findNeedingRouteOptimization",
                query = "SELECT s FROM Shipment s WHERE s.status IN (:statuses) AND s.needsReroute = true")
})
public class Shipment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String trackingNumber;

    @Column(name = "origin_country", nullable = false, length = 80)
    private String originCountry;

    @Column(name = "destination_country", nullable = false, length = 80)
    private String destinationCountry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ShipmentStatus status = ShipmentStatus.CREATED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @OneToOne(mappedBy = "shipment", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private CustomsRecord customsRecord;

    @Column(name = "estimated_delivery")
    private LocalDateTime estimatedDelivery;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "route_priority")
    private Integer routePriority = 1;

    @Column(name = "route_score")
    private Double routeScore = 100.0;

    @Column(name = "needs_reroute")
    private boolean needsReroute = false;

    /** Optimistic lock - guards against lost updates when the timer service and a
     *  REST client update status concurrently. */
    @Version
    @Column(name = "version_no")
    private long versionNo;

    public Shipment() {
    }

    public Shipment(String trackingNumber, String originCountry, String destinationCountry, Vendor vendor,
                     LocalDateTime estimatedDelivery) {
        this.trackingNumber = trackingNumber;
        this.originCountry = originCountry;
        this.destinationCountry = destinationCountry;
        this.vendor = vendor;
        this.estimatedDelivery = estimatedDelivery;
        this.lastUpdated = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.lastUpdated = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry;
    }

    public String getDestinationCountry() {
        return destinationCountry;
    }

    public void setDestinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public Vendor getVendor() {
        return vendor;
    }

    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }

    public CustomsRecord getCustomsRecord() {
        return customsRecord;
    }

    public void setCustomsRecord(CustomsRecord customsRecord) {
        this.customsRecord = customsRecord;
    }

    public LocalDateTime getEstimatedDelivery() {
        return estimatedDelivery;
    }

    public void setEstimatedDelivery(LocalDateTime estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public Integer getRoutePriority() {
        return routePriority;
    }

    public void setRoutePriority(Integer routePriority) {
        this.routePriority = routePriority;
    }

    public Double getRouteScore() {
        return routeScore;
    }

    public void setRouteScore(Double routeScore) {
        this.routeScore = routeScore;
    }

    public boolean isNeedsReroute() {
        return needsReroute;
    }

    public void setNeedsReroute(boolean needsReroute) {
        this.needsReroute = needsReroute;
    }

    public long getVersionNo() {
        return versionNo;
    }
}
