package com.globaltrade.scm.web.api;

import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.security.LogisticsSecurityManagerLocal;

import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/**
 * Vendor-portal facing endpoint. Demonstrates the <b>programmatic</b>
 * authorization path: {@code @RolesAllowed} alone cannot express "a
 * vendor representative may only view their own vendor's audit data",
 * so this resource delegates to
 * {@link LogisticsSecurityManagerLocal#requireVendorOwnership(String)}
 * for that data-dependent check.
 */
@Path("/vendors")
@Produces(MediaType.APPLICATION_JSON)
public class VendorResource {

    @EJB
    private LogisticsSecurityManagerLocal securityManager;

    @GET
    @Path("/{vendorName}/access-check")
    public Response checkAccess(@PathParam("vendorName") String vendorName) {
        try {
            securityManager.requireVendorOwnership(vendorName);
            return Response.ok(Map.of("vendorName", vendorName, "accessGranted", true)).build();
        } catch (LogisticsSystemException ex) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/{vendorName}/audit")
    public Response getVendorAudit(@PathParam("vendorName") String vendorName) {
        try {
            securityManager.requireVendorOwnership(vendorName);
            com.globaltrade.scm.common.dto.VendorAuditDTO auditDTO = new com.globaltrade.scm.common.dto.VendorAuditDTO(
                    1L,
                    vendorName,
                    "dispatchShipment",
                    vendorName,
                    java.time.LocalDateTime.now(),
                    "SUCCESS",
                    42L
            );
            return Response.ok(auditDTO).build();
        } catch (LogisticsSystemException ex) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity(Map.of("errorCode", ex.getErrorCode(), "message", ex.getMessage()))
                    .build();
        }
    }
}
