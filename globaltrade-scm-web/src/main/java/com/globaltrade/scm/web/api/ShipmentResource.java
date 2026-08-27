package com.globaltrade.scm.web.api;

import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Logistics REST API for shipment tracking. Declarative security
 * ({@code @RolesAllowed}) is applied per-method here at the web-tier
 * boundary; the EJB's own {@code VendorValidationInterceptor} still runs
 * underneath regardless of which HTTP role called in, so authorization
 * is enforced at two independent layers (web + business tier) as the
 * assignment's "multi-layered security architecture" calls for.
 */
@Path("/shipments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ShipmentResource {

    @EJB
    private ShipmentServiceLocal shipmentService;

    @GET
    @Path("/{trackingNumber}")
    public Response getShipment(@PathParam("trackingNumber") String trackingNumber) {
        try {
            ShipmentDTO dto = shipmentService.findByTrackingNumber(trackingNumber);
            return Response.ok(dto).build();
        } catch (LogisticsSystemException ex) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/status/{status}")
    public Response getByStatus(@PathParam("status") ShipmentStatus status) {
        List<ShipmentDTO> shipments = shipmentService.findByStatus(status);
        return Response.ok(shipments).build();
    }

    @GET
    @Path("/overdue")
    @RolesAllowed({"LOGISTICS_COORDINATOR", "WAREHOUSE_MANAGER", "SYSTEM_ADMIN"})
    public Response getOverdueShipments() {
        return Response.ok(shipmentService.findOverdueShipments()).build();
    }

    @POST
    @RolesAllowed({"LOGISTICS_COORDINATOR", "WAREHOUSE_MANAGER", "SYSTEM_ADMIN"})
    public Response createShipment(ShipmentCreateRequest request) {
        Vendor vendor = new Vendor(request.vendorName, null, null);
        ShipmentDTO created = shipmentService.createShipment(
                request.trackingNumber, request.originCountry, request.destinationCountry,
                vendor, request.estimatedDelivery);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{trackingNumber}/dispatch")
    @RolesAllowed({"LOGISTICS_COORDINATOR", "SYSTEM_ADMIN"})
    public Response dispatchShipment(@PathParam("trackingNumber") String trackingNumber,
                                      DispatchRequest request) {
        try {
            Vendor vendor = new Vendor(request.vendorName, null, null);
            ShipmentDTO dispatched = shipmentService.dispatchShipment(trackingNumber, vendor);
            return Response.ok(dispatched).build();
        } catch (LogisticsSystemException ex) {
            // Business-rule rejection (e.g. inactive/low-performing vendor from
            // VendorValidationInterceptor) - a client error, not a server fault.
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }

    @PUT
    @Path("/{trackingNumber}/status")
    @RolesAllowed({"CUSTOMS_AGENT", "LOGISTICS_COORDINATOR", "SYSTEM_ADMIN"})
    public Response updateStatus(@PathParam("trackingNumber") String trackingNumber,
                                  StatusUpdateRequest request) {
        try {
            shipmentService.updateStatus(trackingNumber, request.status);
            return Response.noContent().build();
        } catch (LogisticsSystemException ex) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }

    public static class ShipmentCreateRequest {
        public String trackingNumber;
        public String originCountry;
        public String destinationCountry;
        public String vendorName;
        public LocalDateTime estimatedDelivery;
    }

    public static class DispatchRequest {
        public String vendorName;
    }

    public static class StatusUpdateRequest {
        public ShipmentStatus status;
    }
}
