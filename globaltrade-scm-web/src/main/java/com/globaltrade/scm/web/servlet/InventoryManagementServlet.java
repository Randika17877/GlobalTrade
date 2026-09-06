package com.globaltrade.scm.web.servlet;

import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.dto.VendorAuditDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.security.LogisticsSecurityManagerLocal;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "InventoryManagementServlet", urlPatterns = {"/inventory-management", "/dashboard", "/vendor-performance"})
public class InventoryManagementServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(InventoryManagementServlet.class.getName());

    @EJB
    private ShipmentServiceLocal shipmentService;

    @EJB
    private LogisticsSecurityManagerLocal securityManager;

    @EJB
    private com.globaltrade.scm.ejb.service.InventoryServiceBean inventoryService;

    @EJB
    private com.globaltrade.scm.ejb.service.OrderProcessorLocal orderProcessor;

    @EJB
    private com.globaltrade.scm.ejb.service.CarrierGatewayBean carrierGateway;

    @EJB
    private com.globaltrade.scm.ejb.timer.InventoryReplenishTimerBean inventoryReplenishTimer;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/vendor-performance".equals(path)) {
            handleVendorPerformance(request, response);
            return;
        }

        handleDashboard(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/vendor-performance".equals(path)) {
            handleVendorPerformance(request, response);
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("restock".equalsIgnoreCase(action)) {
                String skuCode = request.getParameter("skuCode");
                String locationCode = request.getParameter("locationCode");
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                inventoryService.restockItem(skuCode, locationCode, quantity);
                request.setAttribute("successMessage", "Item SKU " + skuCode + " restocked successfully with " + quantity + " units.");
            } else if ("processOrder".equalsIgnoreCase(action)) {
                String trackingNumber = request.getParameter("trackingNumber");
                String originCountry = request.getParameter("originCountry");
                String destinationCountry = request.getParameter("destinationCountry");
                String vendorName = request.getParameter("vendorName");
                String declarationNumber = request.getParameter("declarationNumber");
                String tariffCode = request.getParameter("tariffCode");

                com.globaltrade.scm.ejb.entity.Vendor vendor = new com.globaltrade.scm.ejb.entity.Vendor(vendorName, null, null);
                com.globaltrade.scm.ejb.entity.Shipment shipment = new com.globaltrade.scm.ejb.entity.Shipment(
                        trackingNumber, originCountry, destinationCountry, vendor, LocalDateTime.now().plusDays(7)
                );

                com.globaltrade.scm.ejb.entity.CustomsRecord customsRecord = null;
                if (declarationNumber != null && !declarationNumber.isBlank()) {
                    customsRecord = new com.globaltrade.scm.ejb.entity.CustomsRecord(
                            shipment, declarationNumber, tariffCode, LocalDateTime.now().plusDays(3)
                    );
                }

                orderProcessor.processOrder(shipment, customsRecord);
                request.setAttribute("successMessage", "Order processed and committed atomically via Bean-Managed Transactions (BMT) for shipment " + trackingNumber);
            } else if ("triggerVendorSweep".equalsIgnoreCase(action)) {
                inventoryReplenishTimer.evaluateVendorPerformance(null);
                request.setAttribute("successMessage", "Triggered manual sweep: vendor evaluation and stock reorder check completed successfully.");
            } else if ("updateSettings".equalsIgnoreCase(action)) {
                String username = (String) request.getSession().getAttribute("user");
                if (username == null) {
                    username = "admin1";
                }
                String email = request.getParameter("email");
                String password = request.getParameter("password");
                String confirmPassword = request.getParameter("confirmPassword");

                if (password != null && !password.trim().isEmpty()) {
                    if (!password.equals(confirmPassword)) {
                        throw new IllegalArgumentException("Passwords do not match.");
                    }
                }

                inventoryService.updateUserProfile(username, email, password);
                request.setAttribute("successMessage", "User profile and SCM settings updated successfully.");
            } else if ("addVendor".equalsIgnoreCase(action)) {
                String vendorName = request.getParameter("vendorName");
                String contactEmail = request.getParameter("contactEmail");
                String country = request.getParameter("country");
                inventoryService.createVendor(vendorName, contactEmail, country);
                request.setAttribute("successMessage", "Vendor '" + vendorName + "' added successfully to database table.");
            } else if ("addWarehouse".equalsIgnoreCase(action)) {
                String locationCode = request.getParameter("locationCode");
                String locationName = request.getParameter("locationName");
                String country = request.getParameter("country");
                inventoryService.createWarehouse(locationCode, locationName, country);
                request.setAttribute("successMessage", "Warehouse '" + locationCode + "' added successfully to database table.");
            } else if ("addInventoryItem".equalsIgnoreCase(action)) {
                String skuCode = request.getParameter("skuCode");
                String productName = request.getParameter("productName");
                String locationCode = request.getParameter("locationCode");
                int availableQty = Integer.parseInt(request.getParameter("availableQty"));
                int reorderThreshold = Integer.parseInt(request.getParameter("reorderThreshold"));
                inventoryService.createInventoryItem(skuCode, productName, locationCode, availableQty, reorderThreshold);
                request.setAttribute("successMessage", "Inventory Item SKU '" + skuCode + "' added successfully to database table.");
            } else if ("addRetryRecord".equalsIgnoreCase(action)) {
                String trackingNumber = request.getParameter("trackingNumber");
                String carrierCode = request.getParameter("carrierCode");
                String originCountry = request.getParameter("originCountry");
                String destinationCountry = request.getParameter("destinationCountry");
                String lastError = request.getParameter("lastError");
                carrierGateway.createManualRetryRecord(trackingNumber, carrierCode, originCountry, destinationCountry, lastError);
                request.setAttribute("successMessage", "Carrier Dispatch Retry Record for '" + trackingNumber + "' added successfully to database table.");
            } else if ("addReplenishmentOrder".equalsIgnoreCase(action)) {
                String skuCode = request.getParameter("skuCode");
                String locationCode = request.getParameter("locationCode");
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                inventoryService.createReplenishmentOrder(skuCode, locationCode, quantity);
                request.setAttribute("successMessage", "Replenishment Purchase Order for SKU '" + skuCode + "' added successfully to database table.");
            }
        } catch (com.globaltrade.scm.common.exception.SupplyChainRollbackException ex) {
            request.setAttribute("errorMessage", "BMT Rollback: " + ex.getMessage());
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Dashboard POST action failed: {0}", ex.getMessage());
            request.setAttribute("errorMessage", "Action failed: " + ex.getMessage());
        }

        handleDashboard(request, response);
    }

    private void handleDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String view = request.getParameter("view");
        if (view == null || view.trim().isEmpty()) {
            view = "overview";
        }
        request.setAttribute("activeView", view);

        try {
            inventoryService.seedDatabase();
            List<ShipmentDTO> inTransit = shipmentService.findByStatus(ShipmentStatus.IN_TRANSIT);
            List<ShipmentDTO> delayed = shipmentService.findByStatus(ShipmentStatus.DELAYED);
            List<ShipmentDTO> exceptions = shipmentService.findByStatus(ShipmentStatus.EXCEPTION);
            List<ShipmentDTO> overdue = shipmentService.findOverdueShipments();

            Map<String, Integer> metrics = new HashMap<>();
            metrics.put("inTransitCount", inTransit.size());
            metrics.put("delayedCount", delayed.size());
            metrics.put("exceptionCount", exceptions.size());
            metrics.put("overdueCount", overdue.size());

            request.setAttribute("metrics", metrics);
            request.setAttribute("inTransitShipments", inTransit);
            request.setAttribute("overdueShipments", overdue);
            request.setAttribute("recentAlerts", exceptions);

            if ("inventory".equalsIgnoreCase(view)) {
                request.setAttribute("inventoryList", inventoryService.findAllInventory());
                request.setAttribute("warehouses", inventoryService.findAllWarehouses());
            } else if ("alerts".equalsIgnoreCase(view)) {
                request.setAttribute("lowStockItems", inventoryService.checkReorderLevels());
                request.setAttribute("retryQueue", carrierGateway.findAllRetryRecords());
            } else if ("settings".equalsIgnoreCase(view)) {
                String username = (String) request.getSession().getAttribute("user");
                if (username == null) {
                    username = "admin1";
                }
                request.setAttribute("userProfile", inventoryService.findUser(username));
            }

        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Failed to load dashboard metrics: {0}", ex.getMessage());
            request.setAttribute("errorMessage", "Error loading system metrics: " + ex.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    private void handleVendorPerformance(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String view = request.getParameter("view");
        if (view != null && !view.trim().isEmpty()) {
            request.setAttribute("activeView", view.trim());
        } else {
            request.setAttribute("activeView", "vendors");
        }

        String vendorCheck = request.getParameter("vendorName");

        if (vendorCheck != null && !vendorCheck.trim().isEmpty()) {
            try {
                securityManager.requireVendorOwnership(vendorCheck.trim());
                request.setAttribute("accessCheckResult", "ACCESS_GRANTED");
                request.setAttribute("checkedVendor", vendorCheck.trim());

                VendorAuditDTO sampleAudit = new VendorAuditDTO(
                        101L,
                        vendorCheck.trim(),
                        "dispatchShipment",
                        vendorCheck.trim(),
                        LocalDateTime.now().minusMinutes(12),
                        "SUCCESS",
                        38L
                );
                request.setAttribute("vendorAudit", sampleAudit);

            } catch (LogisticsSystemException ex) {
                request.setAttribute("accessCheckResult", "ACCESS_DENIED");
                request.setAttribute("errorMessage", ex.getMessage());
                request.setAttribute("errorCode", ex.getErrorCode());
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Vendor access check error: {0}", ex.getMessage());
                request.setAttribute("errorMessage", "Unable to perform vendor ownership verification.");
            }
        }

        request.getRequestDispatcher("/WEB-INF/views/vendor-performance.jsp").forward(request, response);
    }
}
