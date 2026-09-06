package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_item", indexes = {
        @Index(name = "idx_inventory_sku", columnList = "sku_code"),
        @Index(name = "idx_inventory_warehouse", columnList = "warehouse_id")
})
@NamedQueries({
        @NamedQuery(name = "InventoryItem.findBySku",
                query = "SELECT i FROM InventoryItem i WHERE i.skuCode = :skuCode"),
        @NamedQuery(name = "InventoryItem.findBySkuAndWarehouse",
                query = "SELECT i FROM InventoryItem i WHERE i.skuCode = :skuCode AND i.warehouse.id = :warehouseId"),
        @NamedQuery(name = "InventoryItem.findBelowReorder",
                query = "SELECT i FROM InventoryItem i WHERE i.availableQty <= i.reorderThreshold ORDER BY i.availableQty ASC")
})
public class InventoryItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sku_code", nullable = false, length = 60)
    private String skuCode;

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Column(name = "available_qty", nullable = false)
    private int availableQty;

    @Column(name = "reserved_qty", nullable = false)
    private int reservedQty = 0;

    @Column(name = "reorder_threshold", nullable = false)
    private int reorderThreshold;

    @Column(name = "last_restocked")
    private LocalDateTime lastRestocked;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Version
    @Column(name = "version_no")
    private long versionNo;

    protected InventoryItem() {}

    public InventoryItem(String skuCode, String productName, Warehouse warehouse,
                          int availableQty, int reorderThreshold) {
        this.skuCode = skuCode;
        this.productName = productName;
        this.warehouse = warehouse;
        this.availableQty = availableQty;
        this.reorderThreshold = reorderThreshold;
        this.lastUpdated = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getSkuCode() { return skuCode; }
    public String getProductName() { return productName; }
    public Warehouse getWarehouse() { return warehouse; }

    public int getAvailableQty() { return availableQty; }
    public void setAvailableQty(int availableQty) {
        this.availableQty = availableQty;
        this.lastUpdated = LocalDateTime.now();
    }

    public int getReservedQty() { return reservedQty; }
    public void setReservedQty(int reservedQty) { this.reservedQty = reservedQty; }

    public int getReorderThreshold() { return reorderThreshold; }
    public void setReorderThreshold(int reorderThreshold) { this.reorderThreshold = reorderThreshold; }

    public LocalDateTime getLastRestocked() { return lastRestocked; }
    public void setLastRestocked(LocalDateTime lastRestocked) { this.lastRestocked = lastRestocked; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public long getVersionNo() { return versionNo; }

    public boolean isBelowReorderThreshold() {
        return availableQty <= reorderThreshold;
    }
}
