package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.Vendor;
import jakarta.ejb.Local;

import java.util.List;

/**
 * Local business interface for {@link ShipmentServiceBean}, intended for
 * same-JVM callers - primarily the JAX-RS resources in the web tier once
 * both modules are packaged together in the EAR.
 * <p>
 * A local interface is chosen here (rather than remote) as the primary
 * contract because the overwhelming majority of calls originate from the
 * co-located web module: local invocation avoids RMI marshalling and
 * pass-by-value copy overhead, which matters for the assignment's
 * time-critical shipment alert requirement.
 */
@Local
public interface ShipmentServiceLocal {

    ShipmentDTO createShipment(String trackingNumber, String originCountry, String destinationCountry,
                                Vendor vendor, java.time.LocalDateTime estimatedDelivery);

    ShipmentDTO findByTrackingNumber(String trackingNumber) throws LogisticsSystemException;

    List<ShipmentDTO> findByStatus(ShipmentStatus status);

    ShipmentDTO dispatchShipment(String trackingNumber, Vendor vendor) throws LogisticsSystemException;

    void updateStatus(String trackingNumber, ShipmentStatus newStatus) throws LogisticsSystemException;

    List<ShipmentDTO> findOverdueShipments();

    com.globaltrade.scm.common.dto.CustomsDTO findCustomsRecord(String declarationNumber) throws LogisticsSystemException;

    com.globaltrade.scm.common.dto.CustomsDTO clearCustomsRecord(String declarationNumber, String notes) throws LogisticsSystemException;
}
