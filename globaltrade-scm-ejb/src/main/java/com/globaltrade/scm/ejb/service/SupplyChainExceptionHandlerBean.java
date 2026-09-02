package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.enums.ComplianceStatus;
import com.globaltrade.scm.common.exception.CarrierServiceUnavailableException;
import com.globaltrade.scm.common.exception.InsufficientStockException;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;

import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class SupplyChainExceptionHandlerBean {

    private static final Logger LOGGER = Logger.getLogger(SupplyChainExceptionHandlerBean.class.getName());

    @EJB
    private AsyncAuditLoggerBean auditLogger;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void handleCarrierFailure(CarrierServiceUnavailableException ex, String trackingNumber, String principalName) {
        LOGGER.log(Level.WARNING, "[EXCEPTION-ROUTER] Carrier failure on shipment {0}: {1}", new Object[]{trackingNumber, ex.getMessage()});
        auditLogger.persistAuditEvent(principalName, "SYSTEM", "CarrierGateway.dispatch", trackingNumber, 0L, ComplianceStatus.SYSTEM_ERROR, ex.getMessage());
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void handleInventoryFailure(InsufficientStockException ex, String skuCode, String principalName) {
        LOGGER.log(Level.SEVERE, "[EXCEPTION-ROUTER] Insufficient stock on SKU {0}: {1}", new Object[]{skuCode, ex.getMessage()});
        auditLogger.persistAuditEvent(principalName, "SYSTEM", "InventoryService.reserve", skuCode, 0L, ComplianceStatus.COMPLIANCE_VIOLATION, ex.getMessage());
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void handleCustomsFailure(LogisticsSystemException ex, String declarationNumber, String principalName) {
        LOGGER.log(Level.SEVERE, "[EXCEPTION-ROUTER] Customs clearance violation on {0}: {1}", new Object[]{declarationNumber, ex.getMessage()});
        auditLogger.persistAuditEvent(principalName, "SYSTEM", "CustomsTariffService.issueClearance", declarationNumber, 0L, ComplianceStatus.COMPLIANCE_VIOLATION, ex.getMessage());
    }
}
