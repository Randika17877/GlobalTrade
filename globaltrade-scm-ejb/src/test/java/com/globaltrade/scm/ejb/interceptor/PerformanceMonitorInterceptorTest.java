package com.globaltrade.scm.ejb.interceptor;

import jakarta.interceptor.InvocationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PerformanceMonitorInterceptorTest {

    private PerformanceMonitorInterceptor interceptor;
    private InvocationContext context;

    @BeforeEach
    void setUp() throws NoSuchMethodException {
        interceptor = new PerformanceMonitorInterceptor();
        context = mock(InvocationContext.class);

        Method dummyMethod = String.class.getMethod("toString");
        when(context.getMethod()).thenReturn(dummyMethod);
        when(context.getTarget()).thenReturn("TestTarget");
    }

    @Test
    void measuresExecutionTimeAndIncrementsCallCount() throws Exception {
        when(context.proceed()).thenReturn("RESULT");

        Object result = interceptor.monitorPerformance(context);

        assertEquals("RESULT", result);
        assertFalse(PerformanceMonitorInterceptor.getExecutionStats().isEmpty());
        verify(context, times(1)).proceed();
    }

    @Test
    void tracksSlowInvocationsWhenExecutionExceedsThreshold() throws Exception {
        when(context.proceed()).thenAnswer(invocation -> {
            Thread.sleep(220); // Exceeds SLOW_CALL_THRESHOLD_MS (200ms)
            return "SLOW_RESULT";
        });

        Object result = interceptor.monitorPerformance(context);

        assertEquals("SLOW_RESULT", result);
        assertFalse(PerformanceMonitorInterceptor.getSlowCallStats().isEmpty());
    }
}
