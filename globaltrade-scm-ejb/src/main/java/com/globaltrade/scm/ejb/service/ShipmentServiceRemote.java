package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import jakarta.ejb.Remote;

import java.util.List;

/**
 * Remote business interface for {@link ShipmentServiceBean}, published
 * for out-of-process integration with external <b>shipping carrier</b>
 * and <b>vendor systems</b> that run in a separate JVM/server (per the
 * assignment's "integration with shipping carriers... and supplier
 * portals" requirement).
 * <p>
 * Deliberately kept narrower than the local interface: only read/query
 * operations plus status updates are exposed remotely. Carrier systems
 * push status updates but must never be allowed to directly create or
 * dispatch shipments (that stays an internal, locally-invoked concern
 * gated by {@code VendorValidationInterceptor}), which also keeps the
 * by-value argument/return payload crossing the network small.
 */
@Remote
public interface ShipmentServiceRemote {

    ShipmentDTO findByTrackingNumber(String trackingNumber) throws LogisticsSystemException;

    List<ShipmentDTO> findByStatus(ShipmentStatus status);

    void updateStatus(String trackingNumber, ShipmentStatus newStatus) throws LogisticsSystemException;
}
