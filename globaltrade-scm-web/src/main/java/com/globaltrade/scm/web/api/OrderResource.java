package com.globaltrade.scm.web.api;

import com.globaltrade.scm.common.exception.SupplyChainRollbackException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.service.OrderProcessorLocal;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * REST endpoint for transactional order processing utilizing <b>Bean-Managed Transactions (BMT)</b>
 * via {@link OrderProcessorLocal}. Allows creating shipments and international customs declarations
 * as an atomic unit of work with fine-grained transaction controls.
 */
@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    @EJB
    private OrderProcessorLocal orderProcessor;

    @POST
    @RolesAllowed({"LOGISTICS_COORDINATOR", "WAREHOUSE_MANAGER", "SYSTEM_ADMIN"})
    public Response processOrder(OrderProcessRequest request) {
        try {
            Vendor vendor = new Vendor(request.vendorName, null, null);
            Shipment shipment = new Shipment(
                    request.trackingNumber,
                    request.originCountry,
                    request.destinationCountry,
                    vendor,
                    request.estimatedDelivery
            );

            CustomsRecord customsRecord = null;
            if (request.declarationNumber != null && !request.declarationNumber.isBlank()) {
                customsRecord = new CustomsRecord(
                        shipment,
                        request.declarationNumber,
                        request.tariffCode,
                        request.clearanceDeadline
                );
            }

            Long shipmentId = orderProcessor.processOrder(shipment, customsRecord);

            return Response.status(Response.Status.CREATED)
                    .entity(Map.of(
                            "shipmentId", shipmentId,
                            "trackingNumber", request.trackingNumber,
                            "status", shipment.getStatus().name()
                    ))
                    .build();
        } catch (SupplyChainRollbackException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }

    public static class OrderProcessRequest {
        public String trackingNumber;
        public String originCountry;
        public String destinationCountry;
        public String vendorName;
        public LocalDateTime estimatedDelivery;
        public String declarationNumber;
        public String tariffCode;
        public LocalDateTime clearanceDeadline;
    }
}
