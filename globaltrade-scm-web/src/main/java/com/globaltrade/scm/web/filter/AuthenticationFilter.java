package com.globaltrade.scm.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.Principal;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Intercepts incoming web requests to enforce authentication, log request metrics,
 * and ensure session security across protected web views and servlets.
 */
@WebFilter(urlPatterns = {
        "/dashboard",
        "/shipment-tracking",
        "/shipment-details",
        "/customs-clearance",
        "/inventory-management",
        "/vendor-performance",
        "/WEB-INF/views/*"
})
public class AuthenticationFilter implements Filter {

    private static final Logger LOGGER = Logger.getLogger(AuthenticationFilter.class.getName());

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        LOGGER.info("GlobalTrade SCM AuthenticationFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();
        String requestURI = httpRequest.getRequestURI();

        HttpSession session = httpRequest.getSession(false);
        Principal principal = httpRequest.getUserPrincipal();

        boolean isLoggedIn = (session != null && session.getAttribute("user") != null) || principal != null;

        if (!isLoggedIn) {
            LOGGER.log(Level.WARNING, "Unauthenticated access attempt to protected URI: {0}", requestURI);
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login?error=Please+login+to+access+the+logistics+portal");
            return;
        }

        // Set request timing attribute for performance audit logging
        httpRequest.setAttribute("startTime", startTime);

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            LOGGER.log(Level.FINE, "Processed request {0} in {1} ms", new Object[]{requestURI, duration});
        }
    }

    @Override
    public void destroy() {
        LOGGER.info("GlobalTrade SCM AuthenticationFilter destroyed.");
    }
}
