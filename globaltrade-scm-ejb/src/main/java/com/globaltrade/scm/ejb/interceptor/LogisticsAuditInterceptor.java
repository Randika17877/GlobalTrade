package com.globaltrade.scm.ejb.interceptor;

import jakarta.annotation.Resource;
import jakarta.ejb.SessionContext;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LogisticsAuditInterceptor {

    private static final Logger LOGGER = Logger.getLogger(LogisticsAuditInterceptor.class.getName());

    @Resource
    private SessionContext sessionContext;

    @jakarta.inject.Inject
    private jakarta.servlet.http.HttpServletRequest request;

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
