package com.globaltrade.scm.common.enums;

/**
 * Lifecycle states of a shipment as it moves through the GlobalTrade
 * logistics network. Used by {@code ShipmentTrackingTimerBean} to drive
 * automated status transitions and by the audit interceptor to log
 * state changes for customs compliance.
 */
public enum ShipmentStatus {

    CREATED,
    PENDING_CUSTOMS_CLEARANCE,
    CUSTOMS_CLEARED,
    IN_TRANSIT,
    AT_PORT_OF_ENTRY,
    OUT_FOR_DELIVERY,
    DELIVERED,
    DELAYED,
    EXCEPTION,
    CANCELLED
}
