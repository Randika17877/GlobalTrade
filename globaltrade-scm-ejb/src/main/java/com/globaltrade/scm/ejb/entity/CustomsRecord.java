package com.globaltrade.scm.ejb.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Customs declaration data for a shipment crossing an international
 * border. Deliberately modelled as its own entity (rather than columns
 * on {@link Shipment}) since it carries stricter audit-trail and
 * retention obligations under international trade compliance rules.
 */
@Entity
@Table(name = "customs_record")
@NamedQueries({
        @NamedQuery(name = "CustomsRecord.findByDeclarationNumber",
                query = "SELECT c FROM CustomsRecord c WHERE c.declarationNumber = :declarationNumber")
})
public class CustomsRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false, unique = true)
    private Shipment shipment;

    @Column(name = "declaration_number", nullable = false, unique = true, length = 60)
    private String declarationNumber;

    @Column(name = "tariff_code", length = 20)
    private String tariffCode;

    @Column(nullable = false)
    private boolean cleared = false;

    @Column(name = "clearance_deadline")
    private LocalDateTime clearanceDeadline;

    @Column(name = "clearance_date")
    private LocalDateTime clearanceDate;

    @Column(length = 500)
    private String notes;

    public CustomsRecord() {
    }

    public CustomsRecord(Shipment shipment, String declarationNumber, String tariffCode,
                          LocalDateTime clearanceDeadline) {
        this.shipment = shipment;
        this.declarationNumber = declarationNumber;
        this.tariffCode = tariffCode;
        this.clearanceDeadline = clearanceDeadline;
    }

    public Long getId() {
        return id;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public String getDeclarationNumber() {
        return declarationNumber;
    }

    public void setDeclarationNumber(String declarationNumber) {
        this.declarationNumber = declarationNumber;
    }

    public String getTariffCode() {
        return tariffCode;
    }

    public void setTariffCode(String tariffCode) {
        this.tariffCode = tariffCode;
    }

    public boolean isCleared() {
        return cleared;
    }

    public void setCleared(boolean cleared) {
        this.cleared = cleared;
    }

    public LocalDateTime getClearanceDeadline() {
        return clearanceDeadline;
    }

    public void setClearanceDeadline(LocalDateTime clearanceDeadline) {
        this.clearanceDeadline = clearanceDeadline;
    }

    public LocalDateTime getClearanceDate() {
        return clearanceDate;
    }

    public void setClearanceDate(LocalDateTime clearanceDate) {
        this.clearanceDate = clearanceDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
