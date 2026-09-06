package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import jakarta.ejb.Remote;

import java.util.List;

@Remote
public interface ShipmentServiceRemote {

    ShipmentDTO findByTrackingNumber(String trackingNumber) throws LogisticsSystemException;

    List<ShipmentDTO> findByStatus(ShipmentStatus status);

    void updateStatus(String trackingNumber, ShipmentStatus newStatus) throws LogisticsSystemException;
}
