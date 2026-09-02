package com.globaltrade.scm.ejb.interceptor;

import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;

import java.time.LocalDateTime;
import java.util.logging.Logger;

public class ComplianceCheckInterceptor {

    private static final Logger LOGGER = Logger.getLogger(ComplianceCheckInterceptor.class.getName());

    @AroundInvoke
    public Object checkCompliance(InvocationContext ctx) throws Exception {
        Object[] parameters = ctx.getParameters();
        if (parameters != null) {
            for (Object param : parameters) {
                if (param instanceof Shipment) {
                    validateShipmentCompliance((Shipment) param);
                } else if (param instanceof CustomsRecord) {
                    validateCustomsCompliance((CustomsRecord) param);
                } else if (param instanceof Vendor) {
                    validateVendorCompliance((Vendor) param);
                }
            }
        }
        return ctx.proceed();
    }

    private void validateShipmentCompliance(Shipment shipment) throws LogisticsSystemException {
        if (shipment.getOriginCountry() == null || shipment.getOriginCountry().isBlank() ||
                shipment.getDestinationCountry() == null || shipment.getDestinationCountry().isBlank()) {
            throw new LogisticsSystemException("INVALID_ROUTE", "Shipment origin and destination countries must be specified.");
        }

        // International trade check
        if (!shipment.getOriginCountry().equalsIgnoreCase(shipment.getDestinationCountry())) {
            CustomsRecord customs = shipment.getCustomsRecord();
            if (customs == null) {
                throw new LogisticsSystemException("CUSTOMS_DECLARATION_MISSING", "International shipment requires a valid customs record.");
            }
            validateCustomsCompliance(customs);
        }
    }

    private void validateCustomsCompliance(CustomsRecord customs) throws LogisticsSystemException {
        if (customs.getTariffCode() == null || customs.getTariffCode().isBlank()) {
            throw new LogisticsSystemException("HS_TARIFF_CODE_MISSING", "HS Tariff code must be provided for international customs declaration.");
        }
        if (customs.getClearanceDeadline() != null && customs.getClearanceDeadline().isBefore(LocalDateTime.now()) && !customs.isCleared()) {
            LOGGER.warning("Customs clearance deadline expired for declaration: " + customs.getDeclarationNumber());
            throw new LogisticsSystemException("CUSTOMS_DEADLINE_EXPIRED", "Customs clearance deadline has expired for declaration " + customs.getDeclarationNumber());
        }
    }

    private void validateVendorCompliance(Vendor vendor) throws LogisticsSystemException {
        if (!vendor.isActive()) {
            throw new LogisticsSystemException("VENDOR_INACTIVE", "Vendor '" + vendor.getName() + "' is suspended or inactive.");
        }
    }
}
