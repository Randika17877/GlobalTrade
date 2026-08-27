package com.globaltrade.scm.web.api;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activates JAX-RS and roots the Logistics API under {@code /api}. Using
 * an empty {@code Application} subclass (rather than listing resource
 * classes explicitly) lets the runtime discover
 * {@code @Path}-annotated resources automatically, which keeps this
 * class stable as new resources are added.
 */
@ApplicationPath("/api")
public class LogisticsApiApplication extends Application {
}
