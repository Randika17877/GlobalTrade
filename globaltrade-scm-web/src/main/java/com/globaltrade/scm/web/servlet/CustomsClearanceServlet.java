package com.globaltrade.scm.web.servlet;

import com.globaltrade.scm.common.dto.CustomsDTO;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "CustomsClearanceServlet", urlPatterns = {"/customs-clearance"})
public class CustomsClearanceServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(CustomsClearanceServlet.class.getName());

    @EJB
    private ShipmentServiceLocal shipmentService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String declarationNumber = request.getParameter("declarationNumber");
        String view = request.getParameter("view");
        if (view != null && !view.trim().isEmpty()) {
            request.setAttribute("activeView", view.trim());
        } else {
            request.setAttribute("activeView", "customs");
        }

        if (declarationNumber != null && !declarationNumber.trim().isEmpty()) {
            try {
                CustomsDTO record = shipmentService.findCustomsRecord(declarationNumber.trim());
                request.setAttribute("customsRecord", record);
            } catch (LogisticsSystemException ex) {
                request.setAttribute("errorMessage", ex.getMessage());
                request.setAttribute("errorCode", ex.getErrorCode());
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Error retrieving customs record: {0}", ex.getMessage());
                request.setAttribute("errorMessage", "Unable to retrieve declaration details.");
            }
        }

        request.getRequestDispatcher("/WEB-INF/views/customs-declaration.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String declarationNumber = request.getParameter("declarationNumber");
        String notes = request.getParameter("notes");
        String action = request.getParameter("action");

        try {
            if ("clear".equalsIgnoreCase(action) && declarationNumber != null && !declarationNumber.trim().isEmpty()) {
                CustomsDTO cleared = shipmentService.clearCustomsRecord(declarationNumber.trim(), notes);
                request.setAttribute("customsRecord", cleared);
                request.setAttribute("successMessage", "Customs declaration '" + declarationNumber + "' cleared successfully.");
            } else if ("search".equalsIgnoreCase(action) && declarationNumber != null) {
                CustomsDTO record = shipmentService.findCustomsRecord(declarationNumber.trim());
                request.setAttribute("customsRecord", record);
            }
        } catch (LogisticsSystemException ex) {
            request.setAttribute("errorMessage", ex.getMessage());
            request.setAttribute("errorCode", ex.getErrorCode());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error performing customs clearance: {0}", ex.getMessage());
            request.setAttribute("errorMessage", "Customs clearance operation failed: " + ex.getMessage());
        }

        request.getRequestDispatcher("/WEB-INF/views/customs-declaration.jsp").forward(request, response);
    }
}
