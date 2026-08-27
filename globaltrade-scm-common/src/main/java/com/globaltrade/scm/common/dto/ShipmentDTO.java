package com.globaltrade.scm.common.dto;

import com.globaltrade.scm.common.enums.ShipmentStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Transfer object exposed across the EJB remote boundary and serialized
 * over JAX-RS to the web/vendor portal tier. Kept deliberately free of
 * any JPA annotations so the web tier never needs a persistence unit on
 * its classpath.
 */
public class ShipmentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String trackingNumber;
    private String originCountry;
    private String destinationCountry;
    private ShipmentStatus status;
    private String vendorName;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime lastUpdated;
    private boolean customsCleared;

    public ShipmentDTO() {
    }

    public ShipmentDTO(Long id, String trackingNumber, String originCountry, String destinationCountry,
                        ShipmentStatus status, String vendorName, LocalDateTime estimatedDelivery,
                        LocalDateTime lastUpdated, boolean customsCleared) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.originCountry = originCountry;
        this.destinationCountry = destinationCountry;
        this.status = status;
        this.vendorName = vendorName;
        this.estimatedDelivery = estimatedDelivery;
        this.lastUpdated = lastUpdated;
        this.customsCleared = customsCleared;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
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

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public boolean isCustomsCleared() {
        return customsCleared;
    }

    public void setCustomsCleared(boolean customsCleared) {
        this.customsCleared = customsCleared;
    }

    @Override
    public String toString() {
        return "ShipmentDTO{" +
                "id=" + id +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", status=" + status +
                ", vendorName='" + vendorName + '\'' +
                '}';
    }
}
