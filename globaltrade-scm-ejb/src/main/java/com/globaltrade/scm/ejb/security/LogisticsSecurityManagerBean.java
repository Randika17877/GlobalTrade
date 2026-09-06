package com.globaltrade.scm.ejb.security;

import com.globaltrade.scm.common.enums.UserRole;
import com.globaltrade.scm.common.exception.LogisticsSystemException;

import jakarta.annotation.Resource;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;

import java.security.Principal;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
@DeclareRoles({"LOGISTICS_COORDINATOR", "CUSTOMS_AGENT", "WAREHOUSE_MANAGER", "VENDOR_REPRESENTATIVE", "SYSTEM_ADMIN"})
public class LogisticsSecurityManagerBean implements LogisticsSecurityManagerLocal {

    private static final Logger LOGGER = Logger.getLogger(LogisticsSecurityManagerBean.class.getName());

    @Resource
    private SessionContext sessionContext;

    @Inject
    private HttpServletRequest request;

    @Override
    public void requireRole(UserRole requiredRole) throws LogisticsSystemException {
        boolean isInRole = false;
        boolean hasSession = false;
        try {
            if (request != null && request.getSession(false) != null) {
                hasSession = true;
                String role = (String) request.getSession(false).getAttribute("role");
                if (role != null && role.equalsIgnoreCase(requiredRole.name())) {
                    isInRole = true;
                }
            }
        } catch (Exception ignored) {}

        if (!hasSession) {
            isInRole = sessionContext.isCallerInRole(requiredRole.name());
        }

        if (!isInRole) {
            String caller = "unknown";
            try {
                if (request != null && request.getSession(false) != null) {
                    String user = (String) request.getSession(false).getAttribute("user");
                    if (user != null) caller = user;
                }
            } catch (Exception ignored) {}

            if ("unknown".equals(caller)) {
                Principal principal = sessionContext.getCallerPrincipal();
                if (principal != null && !"ANONYMOUS".equalsIgnoreCase(principal.getName())) {
                    caller = principal.getName();
                }
            }

            LOGGER.log(Level.WARNING, "Access denied: ''{0}'' lacks required role {1}",
                    new Object[]{caller, requiredRole});
            throw new LogisticsSystemException("ACCESS_DENIED",
                    "Caller does not hold the required role: " + requiredRole);
        }
    }

    @Override
    public void requireVendorOwnership(String vendorNameOnRequest) throws LogisticsSystemException {

        boolean isAdminOrCoordinator = false;
        boolean hasSession = false;
        try {
            if (request != null && request.getSession(false) != null) {
                hasSession = true;
                String role = (String) request.getSession(false).getAttribute("role");
                if (role != null && (UserRole.SYSTEM_ADMIN.name().equalsIgnoreCase(role)
                        || UserRole.LOGISTICS_COORDINATOR.name().equalsIgnoreCase(role))) {
                    isAdminOrCoordinator = true;
                }
            }
        } catch (Exception ignored) {}

        if (!hasSession) {
            isAdminOrCoordinator = sessionContext.isCallerInRole(UserRole.SYSTEM_ADMIN.name())
                    || sessionContext.isCallerInRole(UserRole.LOGISTICS_COORDINATOR.name());
        }

        if (isAdminOrCoordinator) {
            return;
        }

        String callerName = null;
        try {
            if (request != null && request.getSession(false) != null) {
                callerName = (String) request.getSession(false).getAttribute("user");
            }
        } catch (Exception ignored) {}

        if (callerName == null) {
            Principal principal = sessionContext.getCallerPrincipal();
            callerName = principal != null && !"ANONYMOUS".equalsIgnoreCase(principal.getName()) ? principal.getName() : null;
        }

        if (callerName == null || !callerName.equalsIgnoreCase(vendorNameOnRequest)) {
            LOGGER.log(Level.WARNING,
                    "Access denied: vendor principal ''{0}'' attempted to access data for vendor ''{1}''",
                    new Object[]{callerName, vendorNameOnRequest});
            throw new LogisticsSystemException("ACCESS_DENIED",
                    "Vendor representatives may only access their own organisation's data.");
        }
    }

    @Override
    public void requireCustomsAccess(String trackingNumber) throws LogisticsSystemException {
        try {
            requireRole(UserRole.CUSTOMS_AGENT);
        } catch (LogisticsSystemException ex) {
            requireRole(UserRole.SYSTEM_ADMIN);
        }
    }

    @Override
    public void requireAdminOrCoordinator() throws LogisticsSystemException {
        try {
            requireRole(UserRole.SYSTEM_ADMIN);
        } catch (LogisticsSystemException ex) {
            requireRole(UserRole.LOGISTICS_COORDINATOR);
        }
    }

    @Override
    @RolesAllowed({"SYSTEM_ADMIN", "LOGISTICS_COORDINATOR"})
    public boolean isCallerInEmergencyOverrideRole() {
        return true;
    }
}
