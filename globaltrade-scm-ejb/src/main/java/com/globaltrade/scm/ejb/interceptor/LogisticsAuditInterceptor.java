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
 *   <li><b>Asynchronous persistence</b>: the interceptor delegates the
 *       actual database write to {@code AsyncAuditLoggerBean}, which is
 *       annotated {@code @Asynchronous}. This means the audit write
 *       does not add any synchronous latency to the business method. If
 *       the audit write fails in the background thread, only a server-side
 *       log warning is raised — the business response is never affected.</li>
 *   <li><b>Transaction isolation</b>: {@code AsyncAuditLoggerBean} uses
 *       {@code REQUIRES_NEW}, so the audit record is committed even if
 *       the outer business transaction rolls back. This is exactly the
 *       "durable audit regardless of outcome" semantics required for
 *       trade compliance regulations.</li>
 * </ul>
 */
public class LogisticsAuditInterceptor {

    private static final Logger LOGGER = Logger.getLogger(LogisticsAuditInterceptor.class.getName());

    @Resource
    private SessionContext sessionContext;

    @jakarta.inject.Inject
    private jakarta.servlet.http.HttpServletRequest request;

    /**
     * Injected asynchronous audit logger. The {@code @EJB} injection is
     * available inside interceptors that are managed by the EJB container
     * (i.e. when bound via {@code @Interceptors} on an EJB class), which
     * is the case throughout this module.
     */
    @jakarta.ejb.EJB
    private com.globaltrade.scm.ejb.service.AsyncAuditLoggerBean auditLogger;

    @AroundInvoke
    public Object audit(InvocationContext context) throws Exception {
        String principalName = resolvePrincipal();
        String userRole = resolveRole();
        String target = context.getTarget().getClass().getSimpleName()
                + "." + context.getMethod().getName();
        long start = System.nanoTime();

        LOGGER.log(Level.INFO, "[AUDIT] {0} invoked by ''{1}'' [{2}] at {3}",
                new Object[]{target, principalName, userRole, LocalDateTime.now()});

        try {
            Object result = context.proceed();
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;

            LOGGER.log(Level.INFO, "[AUDIT] {0} completed in {1} ms",
                    new Object[]{target, elapsedMs});

            // ── Asynchronous persistent audit write (non-blocking) ─────────
            if (auditLogger != null) {
                auditLogger.persistAuditEvent(
                        principalName, userRole, target,
                        resolveTargetEntity(context),
                        elapsedMs,
                        com.globaltrade.scm.common.enums.ComplianceStatus.SUCCESS,
                        null);
            }

            return result;

        } catch (com.globaltrade.scm.common.exception.LogisticsSystemException ex) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            LOGGER.log(Level.WARNING, "[AUDIT] {0} COMPLIANCE_VIOLATION after {1} ms: {2}",
                    new Object[]{target, elapsedMs, ex.getMessage()});

            if (auditLogger != null) {
                auditLogger.persistAuditEvent(
                        principalName, userRole, target,
                        resolveTargetEntity(context),
                        elapsedMs,
                        com.globaltrade.scm.common.enums.ComplianceStatus.COMPLIANCE_VIOLATION,
                        ex.getErrorCode() + ": " + ex.getMessage());
            }
            throw ex;

        } catch (Exception ex) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            LOGGER.log(Level.WARNING, "[AUDIT] {0} SYSTEM_ERROR after {1} ms: {2}: {3}",
                    new Object[]{target, elapsedMs, ex.getClass().getSimpleName(), ex.getMessage()});

            if (auditLogger != null) {
                auditLogger.persistAuditEvent(
                        principalName, userRole, target,
                        resolveTargetEntity(context),
                        elapsedMs,
                        com.globaltrade.scm.common.enums.ComplianceStatus.SYSTEM_ERROR,
                        ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }

            // Re-throw unchanged: an audit interceptor must never swallow or
            // alter the outcome of the business method it is observing.
            throw ex;
        }
    }

    private String resolvePrincipal() {
        try {
            if (request != null && request.getSession(false) != null) {
                String user = (String) request.getSession(false).getAttribute("user");
                if (user != null) return user;
            }
        } catch (Exception ignored) {}

        try {
            Principal principal = sessionContext.getCallerPrincipal();
            return principal != null ? principal.getName() : "anonymous";
        } catch (IllegalStateException ex) {
            return "system";
        }
    }

    private String resolveRole() {
        try {
            if (request != null && request.getSession(false) != null) {
                String role = (String) request.getSession(false).getAttribute("role");
                if (role != null) return role;
            }
        } catch (Exception ignored) {}

        try {
            for (String role : new String[]{
                    "SYSTEM_ADMIN", "LOGISTICS_COORDINATOR",
                    "CUSTOMS_AGENT", "WAREHOUSE_MANAGER", "VENDOR_REPRESENTATIVE"}) {
                if (sessionContext.isCallerInRole(role)) return role;
            }
            return "UNKNOWN";
        } catch (IllegalStateException ex) {
            return "system";
        }
    }

    /**
     * Attempts to extract a meaningful target entity identifier (e.g. a
     * tracking number) from the first {@code String} parameter of the
     * invoked method, if one exists. Falls back to null.
     */
    private String resolveTargetEntity(InvocationContext context) {
        try {
            Object[] params = context.getParameters();
            if (params != null && params.length > 0 && params[0] instanceof String s && !s.isBlank()) {
                return s;
            }
        } catch (Exception ignored) {}
        return null;
    }
}
