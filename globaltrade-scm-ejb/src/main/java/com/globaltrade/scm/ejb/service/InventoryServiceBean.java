package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.exception.InsufficientStockException;
import com.globaltrade.scm.ejb.entity.InventoryItem;
import com.globaltrade.scm.ejb.entity.Warehouse;
import com.globaltrade.scm.ejb.interceptor.LogisticsAuditInterceptor;

import jakarta.annotation.security.PermitAll;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.interceptor.Interceptors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
@Interceptors(LogisticsAuditInterceptor.class)
public class InventoryServiceBean {

    private static final Logger LOGGER = Logger.getLogger(InventoryServiceBean.class.getName());

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @EJB
    private AsyncAuditLoggerBean auditLogger;

    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @PermitAll
    public void reserveStockForShipment(String skuCode, int quantity) throws InsufficientStockException {
        InventoryItem item = findItemBySku(skuCode);

        if (item.getAvailableQty() < quantity) {

            throw new InsufficientStockException(skuCode, quantity, item.getAvailableQty());
        }

        em.lock(item, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        item.setAvailableQty(item.getAvailableQty() - quantity);
        item.setReservedQty(item.getReservedQty() + quantity);

        LOGGER.log(Level.INFO,
                "Reserved {0} unit(s) of SKU ''{1}''. Remaining available: {2}.",
                new Object[]{quantity, skuCode, item.getAvailableQty()});
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public List<InventoryItem> checkReorderLevels() {
        List<InventoryItem> belowReorder = em
                .createNamedQuery("InventoryItem.findBelowReorder", InventoryItem.class)
                .getResultList();

        if (!belowReorder.isEmpty()) {
            LOGGER.log(Level.WARNING,
                    "[INVENTORY] {0} SKU(s) are below reorder threshold and require replenishment.",
                    belowReorder.size());
        }
        return belowReorder;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    @PermitAll
    public InventoryItem restockItem(String skuCode, String locationCode, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive: " + quantity);
        }
        InventoryItem item = findItemBySku(skuCode);
        if (item.getAvailableQty() + quantity > 100000) {
            throw new com.globaltrade.scm.common.exception.SupplyChainRollbackException("INVENTORY_CAPACITY_EXCEEDED", "Inventory capacity exceeded for SKU " + skuCode);
        }
        item.setAvailableQty(item.getAvailableQty() + quantity);
        item.setLastRestocked(LocalDateTime.now());

        LOGGER.log(Level.INFO,
                "[INVENTORY] Restocked {0} unit(s) of SKU ''{1}'' at warehouse ''{2}''. New total: {3}.",
                new Object[]{quantity, skuCode, locationCode, item.getAvailableQty()});
        return item;
    }

    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    public void releaseReservation(String skuCode, int quantity) {
        InventoryItem item = findItemBySku(skuCode);
        int release = Math.min(quantity, item.getReservedQty());
        item.setReservedQty(item.getReservedQty() - release);
        item.setAvailableQty(item.getAvailableQty() + release);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<InventoryItem> findAllInventory() {
        return em.createQuery("SELECT i FROM InventoryItem i ORDER BY i.skuCode", InventoryItem.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<com.globaltrade.scm.ejb.entity.Warehouse> findAllWarehouses() {
        return em.createNamedQuery("Warehouse.findAll", com.globaltrade.scm.ejb.entity.Warehouse.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void seedDatabase() {

        if (em.createQuery("SELECT u FROM User u", com.globaltrade.scm.ejb.entity.User.class).getResultList().isEmpty()) {
            com.globaltrade.scm.ejb.entity.UserType adminType = new com.globaltrade.scm.ejb.entity.UserType("SYSTEM_ADMIN");
            com.globaltrade.scm.ejb.entity.UserType coordType = new com.globaltrade.scm.ejb.entity.UserType("LOGISTICS_COORDINATOR");
            com.globaltrade.scm.ejb.entity.UserType customsType = new com.globaltrade.scm.ejb.entity.UserType("CUSTOMS_AGENT");
            com.globaltrade.scm.ejb.entity.UserType vendorType = new com.globaltrade.scm.ejb.entity.UserType("VENDOR_REPRESENTATIVE");
            com.globaltrade.scm.ejb.entity.UserType whType = new com.globaltrade.scm.ejb.entity.UserType("WAREHOUSE_MANAGER");

            em.persist(adminType);
            em.persist(coordType);
            em.persist(customsType);
            em.persist(vendorType);
            em.persist(whType);

            com.globaltrade.scm.ejb.entity.User admin = new com.globaltrade.scm.ejb.entity.User("admin1", "password123", "admin@globaltrade.com", adminType);
            com.globaltrade.scm.ejb.entity.User coordinator = new com.globaltrade.scm.ejb.entity.User("coordinator", "password123", "coordinator@globaltrade.com", coordType);
            com.globaltrade.scm.ejb.entity.User customs = new com.globaltrade.scm.ejb.entity.User("customs_officer", "password123", "customs@globaltrade.com", customsType);
            com.globaltrade.scm.ejb.entity.User acme = new com.globaltrade.scm.ejb.entity.User("Acme_Freight", "password123", "acme@globaltrade.com", vendorType);
            com.globaltrade.scm.ejb.entity.User warehouse = new com.globaltrade.scm.ejb.entity.User("warehouse_mgr", "password123", "warehouse@globaltrade.com", whType);

            em.persist(admin);
            em.persist(coordinator);
            em.persist(customs);
            em.persist(acme);
            em.persist(warehouse);
        }

        if (!em.createQuery("SELECT w FROM Warehouse w", com.globaltrade.scm.ejb.entity.Warehouse.class).getResultList().isEmpty()) {
            return;
        }

        com.globaltrade.scm.ejb.entity.Warehouse wh1 = new com.globaltrade.scm.ejb.entity.Warehouse("WH-US-001", "North American Logistics Hub", "USA");
        com.globaltrade.scm.ejb.entity.Warehouse wh2 = new com.globaltrade.scm.ejb.entity.Warehouse("WH-EU-002", "European Central Warehouse", "GERMANY");
        com.globaltrade.scm.ejb.entity.Warehouse wh3 = new com.globaltrade.scm.ejb.entity.Warehouse("WH-AS-003", "Asia-Pacific Fulfilment Center", "SINGAPORE");

        em.persist(wh1);
        em.persist(wh2);
        em.persist(wh3);

        com.globaltrade.scm.ejb.entity.Vendor v1 = new com.globaltrade.scm.ejb.entity.Vendor("Acme_Freight", "contact@acme.com", "USA");
        com.globaltrade.scm.ejb.entity.Vendor v2 = new com.globaltrade.scm.ejb.entity.Vendor("FedEx", "info@fedex.com", "USA");
        com.globaltrade.scm.ejb.entity.Vendor v3 = new com.globaltrade.scm.ejb.entity.Vendor("DHL", "support@dhl.com", "GERMANY");

        em.persist(v1);
        em.persist(v2);
        em.persist(v3);

        com.globaltrade.scm.ejb.entity.InventoryItem item1 = new com.globaltrade.scm.ejb.entity.InventoryItem(
                "SKU-ELEC-9923", "Industrial Controller PLC-9", wh1, 4, 8
        );
        item1.setReservedQty(2);

        com.globaltrade.scm.ejb.entity.InventoryItem item2 = new com.globaltrade.scm.ejb.entity.InventoryItem(
                "SKU-MED-3004", "Automated Vaccine Synthesizer", wh2, 22, 5
        );

        com.globaltrade.scm.ejb.entity.InventoryItem item3 = new com.globaltrade.scm.ejb.entity.InventoryItem(
                "SKU-AUTO-4711", "Car Steering Assembly Unit", wh3, 3, 10
        );
        item3.setReservedQty(1);

        em.persist(item1);
        em.persist(item2);
        em.persist(item3);

        com.globaltrade.scm.ejb.entity.Shipment s1 = new com.globaltrade.scm.ejb.entity.Shipment(
                "TRK-2026-0001", "SOUTH_KOREA", "USA", v1, LocalDateTime.now().plusDays(7)
        );
        s1.setStatus(com.globaltrade.scm.common.enums.ShipmentStatus.IN_TRANSIT);

        com.globaltrade.scm.ejb.entity.Shipment s2 = new com.globaltrade.scm.ejb.entity.Shipment(
                "TRK-2026-0002", "CHINA", "GERMANY", v3, LocalDateTime.now().plusDays(5)
        );
        s2.setStatus(com.globaltrade.scm.common.enums.ShipmentStatus.IN_TRANSIT);

        com.globaltrade.scm.ejb.entity.Shipment s3 = new com.globaltrade.scm.ejb.entity.Shipment(
                "TRK-2026-0003", "JAPAN", "USA", v2, LocalDateTime.now().minusDays(1)
        );
        s3.setStatus(com.globaltrade.scm.common.enums.ShipmentStatus.DELAYED);

        em.persist(s1);
        em.persist(s2);
        em.persist(s3);
    }

    private InventoryItem findItemBySku(String skuCode) {
        try {
            return em.createNamedQuery("InventoryItem.findBySku", InventoryItem.class)
                    .setParameter("skuCode", skuCode)
                    .getSingleResult();
        } catch (NoResultException ex) {
            throw new jakarta.ejb.EJBException(
                    "Inventory item not found for SKU '" + skuCode + "'.");
        }
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public com.globaltrade.scm.ejb.entity.User findUser(String username) {
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.username = :username", com.globaltrade.scm.ejb.entity.User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException ex) {
            return null;
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void updateUserProfile(String username, String email, String newPassword) {
        com.globaltrade.scm.ejb.entity.User user = findUser(username);
        if (user != null) {
            if (email != null && !email.trim().isEmpty()) {
                user.setEmail(email.trim());
            }
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                user.setPassword(newPassword.trim());
            }
            em.merge(user);
            em.flush();
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public com.globaltrade.scm.ejb.entity.ReplenishmentOrder createReplenishmentOrder(String sku, String warehouse, int qty) {
        com.globaltrade.scm.ejb.entity.ReplenishmentOrder order =
                new com.globaltrade.scm.ejb.entity.ReplenishmentOrder(sku, warehouse, qty, "COMPLETED");
        em.persist(order);
        em.flush();
        return order;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public com.globaltrade.scm.ejb.entity.Vendor createVendor(String name, String email, String country) {
        com.globaltrade.scm.ejb.entity.Vendor v = new com.globaltrade.scm.ejb.entity.Vendor(name, email, country);
        em.persist(v);
        em.flush();
        return v;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public com.globaltrade.scm.ejb.entity.Warehouse createWarehouse(String locationCode, String locationName, String country) {
        com.globaltrade.scm.ejb.entity.Warehouse w = new com.globaltrade.scm.ejb.entity.Warehouse(locationCode, locationName, country);
        em.persist(w);
        em.flush();
        return w;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public InventoryItem createInventoryItem(String skuCode, String productName, String locationCode, int availableQty, int reorderThreshold) {
        Warehouse warehouse = null;
        try {
            warehouse = em.createQuery("SELECT w FROM Warehouse w WHERE w.locationCode = :code", Warehouse.class)
                    .setParameter("code", locationCode)
                    .getSingleResult();
        } catch (NoResultException ex) {
            warehouse = createWarehouse(locationCode, locationCode + " Hub", "GLOBAL");
        }
        InventoryItem item = new InventoryItem(skuCode, productName, warehouse, availableQty, reorderThreshold);
        em.persist(item);
        em.flush();
        return item;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void autoReplenishLowStockItems() {
        List<InventoryItem> items = checkReorderLevels();
        for (InventoryItem item : items) {
            int qtyToOrder = item.getReorderThreshold() * 2 - item.getAvailableQty();
            if (qtyToOrder > 0) {
                String whLocation = item.getWarehouse() != null ? item.getWarehouse().getLocationCode() : "WH-DEFAULT";
                createReplenishmentOrder(item.getSkuCode(), whLocation, qtyToOrder);
                restockItem(item.getSkuCode(), whLocation, qtyToOrder);
            }
        }
    }
}
