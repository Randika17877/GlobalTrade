package com.globaltrade.scm.ejb.interceptor;

import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.CustomsRecord;
import com.globaltrade.scm.ejb.entity.Shipment;
import com.globaltrade.scm.ejb.entity.Vendor;
import jakarta.interceptor.InvocationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComplianceCheckInterceptorTest {

    private ComplianceCheckInterceptor interceptor;
    private InvocationContext context;
    private Vendor vendor;

    @BeforeEach
    void setUp() {
        interceptor = new ComplianceCheckInterceptor();
        context = mock(InvocationContext.class);
        vendor = new Vendor("Acme", "acme@gt.com", "SG");
        vendor.setActive(true);
    }

    @Test
    void allowsValidInternationalShipmentWithClearedCustoms() throws Exception {
        Shipment shipment = new Shipment("GT-1001", "SG", "US", vendor, LocalDateTime.now().plusDays(3));
        CustomsRecord record = new CustomsRecord(shipment, "DEC-001", "HS-847130", LocalDateTime.now().plusDays(2));
        record.setCleared(true);
        shipment.setCustomsRecord(record);

        when(context.getParameters()).thenReturn(new Object[]{shipment});
        when(context.proceed()).thenReturn("SUCCESS");

        Object result = interceptor.checkCompliance(context);
        assertEquals("SUCCESS", result);
        verify(context, times(1)).proceed();
    }

    @Test
    void blocksInternationalShipmentMissingCustomsRecord() throws Exception {
        Shipment shipment = new Shipment("GT-1002", "CN", "DE", vendor, LocalDateTime.now().plusDays(3));
        when(context.getParameters()).thenReturn(new Object[]{shipment});

        LogisticsSystemException ex = assertThrows(LogisticsSystemException.class,
                () -> interceptor.checkCompliance(context));
        assertEquals("CUSTOMS_DECLARATION_MISSING", ex.getErrorCode());
        verify(context, never()).proceed();
    }

    @Test
    void blocksShipmentWithExpiredCustomsDeadline() throws Exception {
        Shipment shipment = new Shipment("GT-1003", "SG", "US", vendor, LocalDateTime.now().plusDays(3));
        CustomsRecord record = new CustomsRecord(shipment, "DEC-003", "HS-847130", LocalDateTime.now().minusDays(1));
        record.setCleared(false);
        shipment.setCustomsRecord(record);

        when(context.getParameters()).thenReturn(new Object[]{shipment});

        LogisticsSystemException ex = assertThrows(LogisticsSystemException.class,
                () -> interceptor.checkCompliance(context));
        assertEquals("CUSTOMS_DEADLINE_EXPIRED", ex.getErrorCode());
        verify(context, never()).proceed();
    }

    @Test
    void blocksShipmentWithEmptyHsTariffCode() throws Exception {
        Shipment shipment = new Shipment("GT-1004", "SG", "US", vendor, LocalDateTime.now().plusDays(3));
        CustomsRecord record = new CustomsRecord(shipment, "DEC-004", "", LocalDateTime.now().plusDays(1));
        record.setCleared(true);
        shipment.setCustomsRecord(record);

        when(context.getParameters()).thenReturn(new Object[]{shipment});

        LogisticsSystemException ex = assertThrows(LogisticsSystemException.class,
                () -> interceptor.checkCompliance(context));
        assertEquals("HS_TARIFF_CODE_MISSING", ex.getErrorCode());
        verify(context, never()).proceed();
    }
}
