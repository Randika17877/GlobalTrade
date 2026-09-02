package com.globaltrade.scm.ejb.interceptor;

import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

public class PerformanceMonitorInterceptor {

    private static final Logger LOGGER = Logger.getLogger(PerformanceMonitorInterceptor.class.getName());
    private static final long SLOW_CALL_THRESHOLD_MS = 200L;

    private static final Map<String, AtomicLong> EXECUTION_COUNTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicLong> SLOW_CALL_COUNTS = new ConcurrentHashMap<>();

    @AroundInvoke
    public Object monitorPerformance(InvocationContext ctx) throws Exception {
        long startTime = System.currentTimeMillis();
        String methodName = ctx.getTarget().getClass().getSimpleName() + "." + ctx.getMethod().getName();

        EXECUTION_COUNTS.computeIfAbsent(methodName, k -> new AtomicLong(0)).incrementAndGet();

        try {
            return ctx.proceed();
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            if (duration > SLOW_CALL_THRESHOLD_MS) {
                SLOW_CALL_COUNTS.computeIfAbsent(methodName, k -> new AtomicLong(0)).incrementAndGet();
                LOGGER.warning(String.format("[PERFORMANCE WARNING] Method '%s' took %d ms (threshold: %d ms).",
                        methodName, duration, SLOW_CALL_THRESHOLD_MS));
            }
        }
    }

    public static Map<String, Long> getExecutionStats() {
        Map<String, Long> stats = new ConcurrentHashMap<>();
        EXECUTION_COUNTS.forEach((k, v) -> stats.put(k, v.get()));
        return stats;
    }

    public static Map<String, Long> getSlowCallStats() {
        Map<String, Long> stats = new ConcurrentHashMap<>();
        SLOW_CALL_COUNTS.forEach((k, v) -> stats.put(k, v.get()));
        return stats;
    }
}
