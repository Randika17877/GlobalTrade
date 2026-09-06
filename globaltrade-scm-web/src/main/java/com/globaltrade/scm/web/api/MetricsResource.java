package com.globaltrade.scm.web.api;

import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.ejb.service.ShipmentServiceLocal;

import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/metrics")
@Produces(MediaType.APPLICATION_JSON)
public class MetricsResource {

    @EJB
    private ShipmentServiceLocal shipmentService;

    @EJB
    private com.globaltrade.scm.ejb.service.AlertServiceBean alertService;

    @GET
    public Response getMetrics() {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("timestamp", LocalDateTime.now().toString());
        metrics.put("inTransitCount", shipmentService.findByStatus(ShipmentStatus.IN_TRANSIT).size());
        metrics.put("delayedCount", shipmentService.findByStatus(ShipmentStatus.DELAYED).size());
        metrics.put("exceptionCount", shipmentService.findByStatus(ShipmentStatus.EXCEPTION).size());
        metrics.put("overdueCount", shipmentService.findOverdueShipments().size());
        if (alertService != null) {
            var openAlerts = alertService.findOpenAlerts();
            metrics.put("openAlertCount", openAlerts.size());
            metrics.put("criticalAlertCount", openAlerts.stream().filter(a -> "CRITICAL".equalsIgnoreCase(a.getSeverity())).count());
        }
        return Response.ok(metrics).build();
    }
}
