package com.globaltrade.scm.ejb.interceptor;

import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.Vendor;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;

import java.util.logging.Level;
import java.util.logging.Logger;

public class VendorValidationInterceptor {

    private static final Logger LOGGER = Logger.getLogger(VendorValidationInterceptor.class.getName());
    private static final double MINIMUM_PERFORMANCE_SCORE = 40.0;

    @AroundInvoke
    public Object validateVendor(InvocationContext context) throws Exception {
        Vendor vendor = findVendorArgument(context.getParameters());

        if (vendor == null) {

            return context.proceed();
        }

        String methodName = context.getMethod() != null ? context.getMethod().getName() : "unknown";

        if (!vendor.isActive()) {
            LOGGER.log(Level.WARNING, "Rejected call to {0} - vendor ''{1}'' is inactive",
                    new Object[]{methodName, vendor.getName()});
            throw new LogisticsSystemException("VENDOR_INACTIVE",
                    "Vendor '" + vendor.getName() + "' is inactive and cannot be used for new logistics operations.");
        }

        if (vendor.getPerformanceScore() < MINIMUM_PERFORMANCE_SCORE) {
            LOGGER.log(Level.WARNING, "Rejected call to {0} - vendor ''{1}'' below minimum performance score ({2})",
                    new Object[]{methodName, vendor.getName(), vendor.getPerformanceScore()});
            throw new LogisticsSystemException("VENDOR_PERFORMANCE_BELOW_THRESHOLD",
                    "Vendor '" + vendor.getName() + "' performance score " + vendor.getPerformanceScore() +
                            " is below the required minimum of " + MINIMUM_PERFORMANCE_SCORE + ".");
        }

        return context.proceed();
    }

    private Vendor findVendorArgument(Object[] parameters) {
        if (parameters == null) {
            return null;
        }
        for (Object param : parameters) {
            if (param instanceof Vendor) {
                return (Vendor) param;
            }
        }
        return null;
    }
}
