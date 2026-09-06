package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.dto.CustomsDTO;
import com.globaltrade.scm.common.dto.ShipmentDTO;
import com.globaltrade.scm.common.enums.ShipmentStatus;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.interceptor.LogisticsAuditInterceptor;
import com.globaltrade.scm.ejb.interceptor.VendorValidationInterceptor;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.interceptor.Interceptors;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
@Interceptors(LogisticsAuditInterceptor.class)
public class ShipmentServiceBean implements ShipmentServiceLocal, ShipmentServiceRemote {

    @PersistenceContext(unitName = "globaltrade-scm-PU")
    private EntityManager em;

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public ShipmentDTO createShipment(String trackingNumber, String originCountry, String destinationCountry,
                                       Vendor vendor, LocalDateTime estimatedDelivery) {
        Vendor managedVendor = em.merge(vendor);
        Shipment shipment = new Shipment(trackingNumber, originCountry, destinationCountry,
                managedVendor, estimatedDelivery);
        em.persist(shipment);
        em.flush();
        return toDto(shipment);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public ShipmentDTO findByTrackingNumber(String trackingNumber) throws LogisticsSystemException {
        try {
            Shipment shipment = em.createNamedQuery("Shipment.findByTrackingNumber", Shipment.class)
                    .setParameter("trackingNumber", trackingNumber)
                    .getSingleResult();
            return toDto(shipment);
        } catch (NoResultException ex) {
            throw new LogisticsSystemException("SHIPMENT_NOT_FOUND",
                    "No shipment found with tracking number '" + trackingNumber + "'.", ex);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<ShipmentDTO> findByStatus(ShipmentStatus status) {
        return em.createNamedQuery("Shipment.findByStatus", Shipment.class)
                .setParameter("status", status)
                .getResultList()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    @Interceptors(VendorValidationInterceptor.class)
    public ShipmentDTO dispatchShipment(String trackingNumber, Vendor vendor) throws LogisticsSystemException {
        Shipment shipment = requireShipment(trackingNumber);
        shipment.setStatus(ShipmentStatus.IN_TRANSIT);
        shipment.setVendor(em.merge(vendor));
        return toDto(shipment);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void updateStatus(String trackingNumber, ShipmentStatus newStatus) throws LogisticsSystemException {
        Shipment shipment = requireShipment(trackingNumber);
        shipment.setStatus(newStatus);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<ShipmentDTO> findOverdueShipments() {
        return em.createNamedQuery("Shipment.findOverdue", Shipment.class)
                .setParameter("now", LocalDateTime.now())
                .getResultList()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public CustomsDTO findCustomsRecord(String declarationNumber) throws LogisticsSystemException {
        try {
            CustomsRecord record = em.createNamedQuery("CustomsRecord.findByDeclarationNumber", CustomsRecord.class)
                    .setParameter("declarationNumber", declarationNumber)
                    .getSingleResult();
            return toCustomsDto(record);
        } catch (NoResultException ex) {
            throw new LogisticsSystemException("CUSTOMS_RECORD_NOT_FOUND",
                    "No customs record found with declaration number '" + declarationNumber + "'.", ex);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public CustomsDTO clearCustomsRecord(String declarationNumber, String notes) throws LogisticsSystemException {
        try {
            CustomsRecord record = em.createNamedQuery("CustomsRecord.findByDeclarationNumber", CustomsRecord.class)
                    .setParameter("declarationNumber", declarationNumber)
                    .getSingleResult();
            record.setCleared(true);
            record.setClearanceDate(LocalDateTime.now());
            if (notes != null && !notes.isBlank()) {
                record.setNotes(notes);
            }
            return toCustomsDto(record);
        } catch (NoResultException ex) {
            throw new LogisticsSystemException("CUSTOMS_RECORD_NOT_FOUND",
                    "No customs record found with declaration number '" + declarationNumber + "'.", ex);
        }
    }

    private Shipment requireShipment(String trackingNumber) throws LogisticsSystemException {
        try {
            return em.createNamedQuery("Shipment.findByTrackingNumber", Shipment.class)
                    .setParameter("trackingNumber", trackingNumber)
                    .getSingleResult();
        } catch (NoResultException ex) {
            throw new LogisticsSystemException("SHIPMENT_NOT_FOUND",
                    "No shipment found with tracking number '" + trackingNumber + "'.", ex);
        }
    }

    private ShipmentDTO toDto(Shipment s) {
        return new ShipmentDTO(
                s.getId(),
                s.getTrackingNumber(),
                s.getOriginCountry(),
                s.getDestinationCountry(),
                s.getStatus(),
                s.getVendor() != null ? s.getVendor().getName() : null,
                s.getEstimatedDelivery(),
                s.getLastUpdated(),
                s.getCustomsRecord() != null && s.getCustomsRecord().isCleared()
        );
    }

    private CustomsDTO toCustomsDto(CustomsRecord c) {
        return new CustomsDTO(
                c.getDeclarationNumber(),
                c.getShipment() != null ? c.getShipment().getTrackingNumber() : null,
                c.getTariffCode(),
                c.isCleared(),
                c.getClearanceDeadline(),
                c.getClearanceDate(),
                c.getNotes()
        );
    }
}
