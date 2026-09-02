package com.globaltrade.scm.web.api;

import com.globaltrade.scm.ejb.entity.SupplyChainAlert;
import com.globaltrade.scm.ejb.service.AlertServiceBean;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/alerts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AlertResource {

    @EJB
    private AlertServiceBean alertService;

    @GET
    public Response getAlerts(@QueryParam("openOnly") @DefaultValue("true") boolean openOnly) {
        List<SupplyChainAlert> alerts = openOnly ? alertService.findOpenAlerts() : alertService.findAllAlerts();
        return Response.ok(alerts).build();
    }

    @PUT
    @Path("/{id}/acknowledge")
    public Response acknowledgeAlert(@PathParam("id") Long id) {
        alertService.acknowledgeAlert(id);
        return Response.ok().entity("{\"status\":\"ACKNOWLEDGED\"}").build();
    }
}
