package com.globaltrade.scm.ejb.security;

import com.globaltrade.scm.common.enums.UserRole;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import jakarta.ejb.Local;

/**
 * Local interface for {@link LogisticsSecurityManagerBean}: programmatic
 * authorization checks that go beyond what declarative
 * {@code @RolesAllowed} can express (e.g. role checks that depend on
 * business data, not just the caller's static role set).
 */
@Local
public interface LogisticsSecurityManagerLocal {

    /**
     * Confirms the current caller holds {@code requiredRole}, throwing a
     * typed, catchable exception rather than letting the container throw
     * an opaque {@code EJBAccessException} - useful when a REST resource
     * needs to translate the failure into a specific HTTP 403 body.
     */
    void requireRole(UserRole requiredRole) throws LogisticsSystemException;

    /**
     * Programmatic, data-dependent authorization: a
     * {@code VENDOR_REPRESENTATIVE} may only act on data belonging to
     * their own vendor organisation - a rule that cannot be expressed
     * with a static {@code @RolesAllowed} declaration alone since it
     * depends on the specific vendor name in the request.
     */
    void requireVendorOwnership(String vendorNameOnRequest) throws LogisticsSystemException;

    void requireCustomsAccess(String trackingNumber) throws LogisticsSystemException;

    void requireAdminOrCoordinator() throws LogisticsSystemException;

    boolean isCallerInEmergencyOverrideRole();
}
