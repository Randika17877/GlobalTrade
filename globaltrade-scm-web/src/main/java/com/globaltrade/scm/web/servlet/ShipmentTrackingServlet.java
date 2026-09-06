package com.globaltrade.scm.web.servlet;

import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "ShipmentTrackingServlet", urlPatterns = {"/shipment-tracking", "/shipment-details"})
public class ShipmentTrackingServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ShipmentTrackingServlet.class.getName());

    @EJB
    private ShipmentServiceLocal shipmentService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String trackingNumber = request.getParameter("trackingNumber");
        String statusParam = request.getParameter("status");
        String filter = request.getParameter("filter");
        String view = request.getParameter("view");

        if (view != null && !view.trim().isEmpty()) {
            request.setAttribute("activeView", view.trim());
        } else {
            request.setAttribute("activeView", "shipments");
        }

        try {
            if (trackingNumber != null && !trackingNumber.trim().isEmpty()) {
                ShipmentDTO shipment = shipmentService.findByTrackingNumber(trackingNumber.trim());
                request.setAttribute("shipment", shipment);
                request.getRequestDispatcher("/WEB-INF/views/shipment-details.jsp").forward(request, response);
                return;
            }

            if ("overdue".equalsIgnoreCase(filter)) {
                List<ShipmentDTO> overdueList = shipmentService.findOverdueShipments();
                request.setAttribute("shipments", overdueList);
                request.setAttribute("activeFilter", "Overdue Shipments");
            } else if (statusParam != null && !statusParam.trim().isEmpty()) {
                ShipmentStatus status = ShipmentStatus.valueOf(statusParam.trim().toUpperCase());
                List<ShipmentDTO> statusList = shipmentService.findByStatus(status);
                request.setAttribute("shipments", statusList);
                request.setAttribute("activeFilter", "Status: " + status.name());
            } else {
                List<ShipmentDTO> inTransitList = shipmentService.findByStatus(ShipmentStatus.IN_TRANSIT);
                request.setAttribute("shipments", inTransitList);
                request.setAttribute("activeFilter", "Active In-Transit Shipments");
            }
        } catch (LogisticsSystemException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("errorCode", ex.getErrorCode());
        } catch (IllegalArgumentException ex) {
            request.setAttribute("errorMessage", "Invalid status filter provided.");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error fetching shipment data: {0}", ex.getMessage());
            request.setAttribute("errorMessage", "System error retrieving shipment data.");
        }

        request.getRequestDispatcher("/WEB-INF/views/shipment-details.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String trackingNumber = request.getParameter("trackingNumber");

        try {
            if ("create".equalsIgnoreCase(action)) {
                String origin = request.getParameter("originCountry");
                String destination = request.getParameter("destinationCountry");
                String vendorName = request.getParameter("vendorName");
                String etaStr = request.getParameter("estimatedDelivery");

                LocalDateTime eta = LocalDateTime.now().plusDays(7);
                if (etaStr != null && !etaStr.isBlank()) {
                    try {
                        eta = LocalDateTime.parse(etaStr);
                    } catch (DateTimeParseException ignored) {
                    }
                }

                Vendor vendor = new Vendor(vendorName, null, origin);
                ShipmentDTO created = shipmentService.createShipment(trackingNumber, origin, destination, vendor, eta);
                request.setAttribute("successMessage", "Shipment '" + created.getTrackingNumber() + "' successfully created.");
                request.setAttribute("shipment", created);

            } else if ("dispatch".equalsIgnoreCase(action)) {
                String vendorName = request.getParameter("vendorName");
                Vendor vendor = new Vendor(vendorName, null, null);
                ShipmentDTO dispatched = shipmentService.dispatchShipment(trackingNumber, vendor);
                request.setAttribute("successMessage", "Shipment '" + dispatched.getTrackingNumber() + "' dispatched with vendor '" + vendorName + "'.");
                request.setAttribute("shipment", dispatched);

            } else if ("updateStatus".equalsIgnoreCase(action)) {
                String newStatusStr = request.getParameter("newStatus");
                ShipmentStatus newStatus = ShipmentStatus.valueOf(newStatusStr.toUpperCase());
                shipmentService.updateStatus(trackingNumber, newStatus);
                ShipmentDTO updated = shipmentService.findByTrackingNumber(trackingNumber);
                request.setAttribute("successMessage", "Status for '" + trackingNumber + "' updated to " + newStatus.name() + ".");
                request.setAttribute("shipment", updated);
            }
        } catch (LogisticsSystemException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("errorCode", ex.getErrorCode());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error processing shipment action: {0}", ex.getMessage());
            request.setAttribute("errorMessage", "Operation failed: " + ex.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/shipment-details.jsp").forward(request, response);
    }
}
