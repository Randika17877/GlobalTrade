package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Physical warehouse location holding inventory items.
 * <p>
 * {@code InventoryItem} instances reference a {@code Warehouse} via a
 * many-to-one relationship, supporting multi-warehouse stock queries
 * (e.g. "which warehouse has sufficient stock of SKU X to fulfil
 * shipment Y?").
 */
@Entity
@Table(name = "warehouse", indexes = {
        @Index(name = "idx_warehouse_location_code", columnList = "location_code")
})
@NamedQuery(name = "Warehouse.findAll",
        query = "SELECT w FROM Warehouse w ORDER BY w.locationCode")
public class Warehouse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "location_code", nullable = false, unique = true, length = 20)
    private String locationCode;

    @Column(name = "location_name", nullable = false, length = 150)
    private String locationName;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected Warehouse() {}

    public Warehouse(String locationCode, String locationName, String country) {
        this.locationCode = locationCode;
        this.locationName = locationName;
        this.country = country;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getLocationCode() { return locationCode; }
    public String getLocationName() { return locationName; }
    public String getCountry() { return country; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
