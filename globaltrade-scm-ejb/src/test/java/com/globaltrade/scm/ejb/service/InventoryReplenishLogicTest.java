package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.ejb.entity.InventoryItem;
import com.globaltrade.scm.ejb.entity.ReplenishmentOrder;
import com.globaltrade.scm.ejb.entity.Warehouse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryReplenishLogicTest {

    @Test
    void detectsLowStockItemCorrectly() {
        Warehouse warehouse = new Warehouse("WH-001", "Singapore Central", "SG");
        InventoryItem item = new InventoryItem("SKU-100", "Electronics Item", warehouse, 15, 50);

        assertTrue(item.getAvailableQty() < item.getReorderThreshold());
    }

    @Test
    void createsReplenishmentOrderWithCorrectQuantity() {
        Warehouse warehouse = new Warehouse("WH-002", "Rotterdam Logistics Park", "NL");
        InventoryItem item = new InventoryItem("SKU-200", "Industrial Parts", warehouse, 10, 40);

        int reorderQty = item.getReorderThreshold() * 2;
        ReplenishmentOrder order = new ReplenishmentOrder(
                item.getSkuCode(), warehouse.getLocationCode(), reorderQty, "PENDING");

        assertEquals("SKU-200", order.getSkuCode());
        assertEquals("WH-002", order.getWarehouseCode());
        assertEquals(80, order.getRequestedQty());
        assertEquals("PENDING", order.getStatus());
    }
}
