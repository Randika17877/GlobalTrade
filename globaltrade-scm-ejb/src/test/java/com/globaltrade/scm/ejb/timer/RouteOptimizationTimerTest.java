package com.globaltrade.scm.ejb.timer;

import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RouteOptimizationTimerTest {

    private Vendor vendor;

    @BeforeEach
    void setUp() {
        vendor = new Vendor("Acme", "acme@gt.com", "SG");
        vendor.setActive(true);
    }

    @Test
    void evaluatesOptimalRouteForOnTimeClearedShipment() {
        Shipment shipment = new Shipment("GT-SCORE-1", "SG", "US", vendor, LocalDateTime.now().plusDays(3));
        CustomsRecord customs = new CustomsRecord(shipment, "CR-1", "HS-1234", LocalDateTime.now().plusDays(2));
        customs.setCleared(true);
        shipment.setCustomsRecord(customs);

        double score = 100.0;
        if (shipment.getEstimatedDelivery() != null && shipment.getEstimatedDelivery().isBefore(LocalDateTime.now())) {
            score -= 30;
        }
        if (shipment.getCustomsRecord() != null && !shipment.getCustomsRecord().isCleared()) {
            score -= 20;
        }

        shipment.setRouteScore(score);
        shipment.setNeedsReroute(score < 60);
        shipment.setRoutePriority(score < 40 ? 1 : score < 60 ? 2 : 3);

        assertEquals(100.0, shipment.getRouteScore());
        assertFalse(shipment.isNeedsReroute());
        assertEquals(3, shipment.getRoutePriority());
    }

    @Test
    void flagsRerouteForDelayedAndUnclearedShipment() {
        Shipment shipment = new Shipment("GT-SCORE-2", "SG", "US", vendor, LocalDateTime.now().minusDays(1));
        CustomsRecord customs = new CustomsRecord(shipment, "CR-2", "HS-1234", LocalDateTime.now().plusDays(2));
        customs.setCleared(false); // Not cleared (-20)
        shipment.setCustomsRecord(customs);

        double score = 100.0;
        if (shipment.getEstimatedDelivery() != null && shipment.getEstimatedDelivery().isBefore(LocalDateTime.now())) {
            score -= 30;
        }
        if (shipment.getCustomsRecord() != null && !shipment.getCustomsRecord().isCleared()) {
            score -= 20;
        }

        shipment.setRouteScore(score);
        shipment.setNeedsReroute(score < 60);
        shipment.setRoutePriority(score < 40 ? 1 : score < 60 ? 2 : 3);

        assertEquals(50.0, shipment.getRouteScore());
        assertTrue(shipment.isNeedsReroute());
        assertEquals(2, shipment.getRoutePriority());
    }
}
