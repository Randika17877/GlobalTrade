package com.globaltrade.scm.common.enums;

/**
 * Application roles mapped through the Jakarta EE security realm and
 * referenced by {@code @RolesAllowed} / {@code @DeclareRoles} declarative
 * security and by {@code LogisticsSecurityManagerBean} for programmatic
 * authorization checks.
 */
public enum UserRole {

    /** Internal staff who coordinate day-to-day logistics operations. */
    LOGISTICS_COORDINATOR,

    /** Customs officials with read/write access to CustomsRecord data. */
    CUSTOMS_AGENT,

    /** Warehouse managers responsible for inventory and route data. */
    WAREHOUSE_MANAGER,

    /** External vendor/supplier portal users - restricted, scoped access. */
    VENDOR_REPRESENTATIVE,

    /** Full administrative access, used sparingly and always audited. */
    SYSTEM_ADMIN
}
