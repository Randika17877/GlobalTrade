package com.globaltrade.scm.ejb.service;

import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.Vendor;
import com.globaltrade.scm.ejb.interceptor.VendorValidationInterceptor;
import jakarta.interceptor.InvocationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit-tests {@link VendorValidationInterceptor} in isolation using a
 * mocked {@link InvocationContext}, i.e. <b>without</b> a live EJB
 * container - appropriate for testing an interceptor's business logic,
 * as opposed to container-managed concerns (transaction propagation,
 * timer persistence) which are covered by the Arquillian tests instead.
 */
class VendorValidationInterceptorTest {

    private VendorValidationInterceptor interceptor;
    private InvocationContext context;

    @BeforeEach
    void setUp() {
        interceptor = new VendorValidationInterceptor();
        context = mock(InvocationContext.class);
    }

    @Test
    void allowsCallWhenVendorIsActiveAndAboveThreshold() throws Exception {
        Vendor vendor = new Vendor("Acme Freight", "ops@acme.example", "Singapore");
        vendor.setActive(true);
        vendor.setPerformanceScore(85.0);

        when(context.getParameters()).thenReturn(new Object[]{vendor});
        when(context.proceed()).thenReturn("OK");

        Object result = interceptor.validateVendor(context);

        assertEquals("OK", result);
        verify(context, times(1)).proceed();
    }

    @Test
    void rejectsCallWhenVendorIsInactive() throws Exception {
        Vendor vendor = new Vendor("Slow Shipping Co", "ops@slow.example", "Vietnam");
        vendor.setActive(false);
        vendor.setPerformanceScore(90.0);

        when(context.getParameters()).thenReturn(new Object[]{vendor});

        LogisticsSystemException ex = assertThrows(LogisticsSystemException.class,
                () -> interceptor.validateVendor(context));

        assertEquals("VENDOR_INACTIVE", ex.getErrorCode());
        verify(context, never()).proceed();
    }

    @Test
    void rejectsCallWhenPerformanceScoreBelowThreshold() throws Exception {
        Vendor vendor = new Vendor("Struggling Logistics", "ops@struggling.example", "Kenya");
        vendor.setActive(true);
        vendor.setPerformanceScore(10.0);

        when(context.getParameters()).thenReturn(new Object[]{vendor});

        LogisticsSystemException ex = assertThrows(LogisticsSystemException.class,
                () -> interceptor.validateVendor(context));

        assertEquals("VENDOR_PERFORMANCE_BELOW_THRESHOLD", ex.getErrorCode());
        verify(context, never()).proceed();
    }

    @Test
    void proceedsUnvalidatedWhenNoVendorArgumentPresent() throws Exception {
        when(context.getParameters()).thenReturn(new Object[]{"trackingNumber-123"});
        when(context.proceed()).thenReturn("OK");

        Object result = interceptor.validateVendor(context);

        assertEquals("OK", result);
        verify(context, times(1)).proceed();
    }
}
