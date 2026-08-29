package com.globaltrade.scm.common.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO representing international trade customs declaration status and audit details.
 */
public class CustomsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String declarationNumber;
    private String trackingNumber;
    private String tariffCode;
    private boolean cleared;
    private LocalDateTime clearanceDeadline;
    private LocalDateTime clearanceDate;
    private String notes;

    public CustomsDTO() {
    }

    public CustomsDTO(String declarationNumber, String trackingNumber, String tariffCode,
                      boolean cleared, LocalDateTime clearanceDeadline, LocalDateTime clearanceDate, String notes) {
        this.declarationNumber = declarationNumber;
        this.trackingNumber = trackingNumber;
        this.tariffCode = tariffCode;
        this.cleared = cleared;
        this.clearanceDeadline = clearanceDeadline;
        this.clearanceDate = clearanceDate;
        this.notes = notes;
    }

    public String getDeclarationNumber() {
        return declarationNumber;
    }

    public void setDeclarationNumber(String declarationNumber) {
        this.declarationNumber = declarationNumber;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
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
