package com.globaltrade.scm.web.servlet;

import com.globaltrade.scm.ejb.service.LoginService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller handling user authentication, session initiation, and secure logout.
 */
@WebServlet(name = "AuthLoginServlet", urlPatterns = {"/login", "/logout"})
public class AuthLoginServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AuthLoginServlet.class.getName());

    @EJB
    private LoginService loginService;

    @EJB
    private com.globaltrade.scm.ejb.service.RefreshTokenService refreshTokenService;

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

        // Validate credentials strictly using LoginService
        boolean isValidUser = false;
        if (loginService != null) {
            isValidUser = loginService.validate(username, password);
        }

        if (!isValidUser) {
            LOGGER.log(Level.WARNING, "Failed login attempt for user ''{0}'': Invalid username or password.", username);
            request.setAttribute("errorMessage", "Invalid username or password.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // Retrieve mapped user role if available from LoginService
        if (loginService != null) {
            Set<String> roles = loginService.getRoles(username);
            if (roles != null && !roles.isEmpty()) {
                role = roles.iterator().next();
            }
        }

        if (role == null || role.trim().isEmpty()) {
            role = "LOGISTICS_COORDINATOR";
        }

        // Attempt container login if supported
        try {
            if (request.getUserPrincipal() == null) {
                try {
                    request.login(username, password);
                } catch (ServletException ex) {
                    LOGGER.log(Level.FINE, "Container login bypassed: {0}", ex.getMessage());
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Login attempt error for user ''{0}'': {1}", new Object[]{username, e.getMessage()});
        }

        String jwtToken = com.globaltrade.scm.web.util.JWTUtil.generateToken(username, Set.of(role));

        String refreshTokenStr = null;
        if (refreshTokenService != null) {
            try {
                com.globaltrade.scm.ejb.entity.RefreshToken rt = refreshTokenService.create(username);
                refreshTokenStr = rt.getToken();
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Could not save refresh token to database: {0}", ex.getMessage());
            }
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("user", username);
        session.setAttribute("role", role);
        session.setAttribute("jwtToken", jwtToken);
        if (refreshTokenStr != null) {
            session.setAttribute("refreshToken", refreshTokenStr);
        }
        session.setAttribute("vendorName", username); // Default vendor scoping mapping for vendor representatives
        session.setAttribute("loginTime", LocalDateTime.now());

        jakarta.servlet.http.Cookie tokenCookie = new jakarta.servlet.http.Cookie("jwt_token", jwtToken);
        tokenCookie.setPath(request.getContextPath());
        tokenCookie.setHttpOnly(true);
        response.addCookie(tokenCookie);

        if (refreshTokenStr != null) {
            jakarta.servlet.http.Cookie refreshCookie = new jakarta.servlet.http.Cookie("refresh_token", refreshTokenStr);
            refreshCookie.setPath(request.getContextPath());
            refreshCookie.setHttpOnly(true);
            refreshCookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
            response.addCookie(refreshCookie);
        }

        LOGGER.log(Level.INFO, "User ''{0}'' logged in successfully with role ''{1}''.", new Object[]{username, role});

        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}
