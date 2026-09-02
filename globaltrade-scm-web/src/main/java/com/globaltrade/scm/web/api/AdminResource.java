package com.globaltrade.scm.web.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("SYSTEM_ADMIN")
public class AdminResource {

    @GET
    @Path("/profile")
    public Response profile() {
        return Response.ok().entity("Admin Profile").build();
    }
}
