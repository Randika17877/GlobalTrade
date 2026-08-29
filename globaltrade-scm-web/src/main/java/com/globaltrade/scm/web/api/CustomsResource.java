package com.globaltrade.scm.web.api;

import com.globaltrade.scm.common.dto.CustomsDTO;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/**
 * REST endpoint for international trade customs declaration clearance and status audit.
 */
@Path("/customs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomsResource {

    @EJB
    private ShipmentServiceLocal shipmentService;

    @GET
    @Path("/{declarationNumber}")
    @RolesAllowed({"CUSTOMS_AGENT", "LOGISTICS_COORDINATOR", "SYSTEM_ADMIN"})
    public Response getCustomsRecord(@PathParam("declarationNumber") String declarationNumber) {
        try {
            CustomsDTO dto = shipmentService.findCustomsRecord(declarationNumber);
            return Response.ok(dto).build();
        } catch (LogisticsSystemException ex) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }

    @PUT
    @Path("/{declarationNumber}/clear")
    @RolesAllowed({"CUSTOMS_AGENT", "SYSTEM_ADMIN"})
    public Response clearCustomsRecord(@PathParam("declarationNumber") String declarationNumber,
                                        CustomsClearanceRequest request) {
        try {
            String notes = request != null ? request.notes : null;
            CustomsDTO cleared = shipmentService.clearCustomsRecord(declarationNumber, notes);
            return Response.ok(cleared).build();
        } catch (LogisticsSystemException ex) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }

    public static class CustomsClearanceRequest {
        public String notes;
    }
}
