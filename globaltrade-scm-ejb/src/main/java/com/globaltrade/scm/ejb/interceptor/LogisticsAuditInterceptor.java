package com.globaltrade.scm.ejb.interceptor;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Class-level (bean-level) interceptor that provides a cross-cutting
 * <b>audit logging</b> and <b>performance monitoring</b> concern for
 * every business method it is bound to.
 * <p>
 * Design decisions worth calling out for the critical-analysis report:
 * <ul>
 *   <li><b>Class-level vs. method-level</b>: this interceptor is applied
 *       at the class level (see {@code ejb-jar.xml} / {@code @Interceptors}
 *       on {@code ShipmentServiceBean} and {@code TransactionalOrderProcessorBean})
 *       because auditing and timing are concerns that should apply
 *       uniformly to every business method of those beans, unlike
 *       {@link VendorValidationInterceptor} which is scoped to only the
 *       methods that actually touch vendor data.</li>
 *   <li><b>Interceptor chain ordering</b>: this interceptor runs first
 *       (outermost) so that the timing measurement captures the full
 *       cost of {@code VendorValidationInterceptor} plus the business
 *       method, giving an accurate end-to-end performance figure. Order
 *       is controlled in {@code ejb-jar.xml}'s
 *       {@code <interceptor-order>}.</li>
 *   <li><b>Performance impact</b>: the interceptor does only
 *       constant-time work (a log statement and two
 *       {@code System.nanoTime()} calls) per invocation, so its overhead
 *       is negligible relative to typical database round-trips in the
 *       business methods it wraps.</li>
 * </ul>
 */
public class LogisticsAuditInterceptor {

    private static final Logger LOGGER = Logger.getLogger(LogisticsAuditInterceptor.class.getName());

    @Resource
    private SessionContext sessionContext;

    @AroundInvoke
    public Object audit(InvocationContext context) throws Exception {
        String principalName = resolvePrincipal();
        String target = context.getTarget().getClass().getSimpleName() + "." + context.getMethod().getName();
        long start = System.nanoTime();

        LOGGER.log(Level.INFO, "[AUDIT] {0} invoked by ''{1}'' at {2}",
                new Object[]{target, principalName, LocalDateTime.now()});

        try {
            Object result = context.proceed();
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            LOGGER.log(Level.INFO, "[AUDIT] {0} completed successfully in {1} ms", new Object[]{target, elapsedMs});
            return result;
        } catch (Exception ex) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            LOGGER.log(Level.WARNING, "[AUDIT] {0} failed after {1} ms with {2}: {3}",
                    new Object[]{target, elapsedMs, ex.getClass().getSimpleName(), ex.getMessage()});
            // Re-throw unchanged: an audit interceptor must never swallow or
            // alter the outcome of the business method it is observing.
            throw ex;
        }
    }

    private String resolvePrincipal() {
        try {
            Principal principal = sessionContext.getCallerPrincipal();
            return principal != null ? principal.getName() : "anonymous";
        } catch (IllegalStateException ex) {
            // SessionContext not available in this interceptor invocation context
            // (e.g. invoked from a lifecycle callback) - fall back gracefully.
            return "system";
        }
    }
}
