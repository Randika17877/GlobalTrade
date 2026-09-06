package com.globaltrade.scm.ejb.security;

import com.globaltrade.scm.common.enums.UserRole;
import com.globaltrade.scm.common.exception.LogisticsSystemException;
import jakarta.ejb.Local;

@Local
public interface LogisticsSecurityManagerLocal {

    void requireRole(UserRole requiredRole) throws LogisticsSystemException;

    void requireVendorOwnership(String vendorNameOnRequest) throws LogisticsSystemException;

    void requireCustomsAccess(String trackingNumber) throws LogisticsSystemException;

    void requireAdminOrCoordinator() throws LogisticsSystemException;

    boolean isCallerInEmergencyOverrideRole();
}
