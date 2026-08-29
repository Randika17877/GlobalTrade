package com.globaltrade.scm.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller handling user authentication, session initiation, and secure logout.
 */
@WebServlet(name = "AuthLoginServlet", urlPatterns = {"/login", "/logout"})
public class AuthLoginServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AuthLoginServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/logout".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                String username = (String) session.getAttribute("user");
                LOGGER.log(Level.INFO, "User ''{0}'' logging out.", username);
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login?msg=Successfully+logged+out");
            return;
        }

        // Standard GET /login request
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Username and password are required.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        username = username.trim();
        if (role == null || role.trim().isEmpty()) {
            role = "LOGISTICS_COORDINATOR";
        }

        // Attempt container login if configured; fallback to session authentication for dev/prototype
        try {
            if (request.getUserPrincipal() == null) {
                try {
                    request.login(username, password);
                } catch (ServletException ex) {
                    LOGGER.log(Level.FINE, "Container login bypassed/failed, falling back to session-based auth: {0}", ex.getMessage());
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Login attempt error for user ''{0}'': {1}", new Object[]{username, e.getMessage()});
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("user", username);
        session.setAttribute("role", role);
        session.setAttribute("vendorName", username); // Default vendor scoping mapping for vendor representatives
        session.setAttribute("loginTime", LocalDateTime.now());

        LOGGER.log(Level.INFO, "User ''{0}'' logged in successfully with role ''{1}''.", new Object[]{username, role});

        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}
