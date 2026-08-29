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

/**
 * Main dashboard controller for logistics inventory management, operational metrics, and vendor performance monitoring.
 */
@WebServlet(name = "InventoryManagementServlet", urlPatterns = {"/inventory-management", "/dashboard", "/vendor-performance"})
public class InventoryManagementServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(InventoryManagementServlet.class.getName());

    @EJB
    private ShipmentServiceLocal shipmentService;

    @EJB
    private LogisticsSecurityManagerLocal securityManager;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/vendor-performance".equals(path)) {
            handleVendorPerformance(request, response);
            return;
        }

        // Default handling for /dashboard and /inventory-management
        handleDashboard(request, response);
    }

    private void handleDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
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

        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Failed to load dashboard metrics: {0}", ex.getMessage());
            request.setAttribute("errorMessage", "Error loading system metrics.");
        }

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    private void handleVendorPerformance(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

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
