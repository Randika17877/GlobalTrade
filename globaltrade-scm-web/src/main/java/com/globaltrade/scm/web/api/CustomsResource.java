package com.globaltrade.scm.web.api;

import com.globaltrade.scm.common.dto.CustomsDTO;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/customs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomsResource {

    @EJB
    private ShipmentServiceLocal shipmentService;

    @GET
    @Path("/compliance/rules")
    @RolesAllowed({"CUSTOMS_AGENT", "LOGISTICS_COORDINATOR", "SYSTEM_ADMIN"})
    public Response getComplianceRules() {
        List<Map<String, String>> rules = List.of(
            Map.of("ruleId", "RULE-COMP-01", "name", "Route Validation", "requirement", "Origin & destination countries must be explicitly defined", "errorCode", "INVALID_ROUTE", "status", "ACTIVE"),
            Map.of("ruleId", "RULE-COMP-02", "name", "Customs Record Linkage", "requirement", "International shipments require active declaration entry", "errorCode", "CUSTOMS_DECLARATION_MISSING", "status", "ACTIVE"),
            Map.of("ruleId", "RULE-COMP-03", "name", "HS Tariff Verification", "requirement", "Valid Harmonized Tariff Code must be provided for clearance", "errorCode", "HS_TARIFF_CODE_MISSING", "status", "ACTIVE"),
            Map.of("ruleId", "RULE-COMP-04", "name", "Deadline Expiration Check", "requirement", "Clearance must complete before declared SLA deadline", "errorCode", "CUSTOMS_DEADLINE_EXPIRED", "status", "MONITORED"),
            Map.of("ruleId", "RULE-COMP-05", "name", "Vendor Status Audit", "requirement", "Carrier/Vendor status must be ACTIVE & certified", "errorCode", "VENDOR_INACTIVE", "status", "ACTIVE")
        );
        return Response.ok(rules).build();
    }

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
