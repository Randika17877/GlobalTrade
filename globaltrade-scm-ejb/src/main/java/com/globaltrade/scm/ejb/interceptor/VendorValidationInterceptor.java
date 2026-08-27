package com.globaltrade.scm.ejb.interceptor;

import com.globaltrade.scm.common.exception.LogisticsSystemException;
import com.globaltrade.scm.ejb.entity.Vendor;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Method-level interceptor that enforces a business/regulatory
 * pre-condition before a business method is allowed to run: the
 * {@link Vendor} argument of the intercepted method must be
 * {@code active} and hold a minimum performance score.
 * <p>
 * This is deliberately bound at the <b>method level</b> (applied only to
 * {@code ShipmentServiceBean#dispatchShipment} and
 * {@code TransactionalOrderProcessorBean#processOrder}) rather than the
 * class level, because most methods on those beans (e.g. read-only
 * lookups) do not need vendor validation and paying its cost there would
 * be wasted work - an example of the method-level vs. class-level
 * interceptor trade-off called for in the assignment brief.
 * <p>
 * Throws the checked {@link LogisticsSystemException} (an
 * {@code @ApplicationException(rollback = false)}), so a failed
 * validation is treated as an expected business-rule rejection rather
 * than a system failure: the caller receives a clear, typed reason and
 * any surrounding audit-log transaction is still allowed to commit.
 */
public class VendorValidationInterceptor {

    private static final Logger LOGGER = Logger.getLogger(VendorValidationInterceptor.class.getName());
    private static final double MINIMUM_PERFORMANCE_SCORE = 40.0;

    @AroundInvoke
    public Object validateVendor(InvocationContext context) throws Exception {
        Vendor vendor = findVendorArgument(context.getParameters());

        if (vendor == null) {
            // No Vendor parameter on this particular overload - nothing to validate,
            // let the call proceed rather than failing closed on an unrelated method.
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
