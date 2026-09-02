package com.globaltrade.scm.web.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.globaltrade.scm.web.util.JWTUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.AuthenticationException;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.HttpAuthenticationMechanism;
import jakarta.security.enterprise.authentication.mechanism.http.HttpMessageContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class JWTAuthMechanism implements HttpAuthenticationMechanism {

    @Override
    public AuthenticationStatus validateRequest(HttpServletRequest request, HttpServletResponse response, HttpMessageContext context)
            throws AuthenticationException {

        String token = extractToken(request);

        if (token != null && !token.trim().isEmpty()) {
            if (JWTUtil.isValid(token)) {
                DecodedJWT jwt = JWTUtil.parseToken(token);

                String username = jwt.getSubject();
                List<String> rolesList = jwt.getClaim("roles").asList(String.class);
                Set<String> roles = rolesList != null ? new HashSet<>(rolesList) : Set.of();

                return context.notifyContainerAboutLogin(username, roles);
            } else {
                if (context.isProtected()) {
                    return context.responseUnauthorized();
                }
            }
        }

        // Fallback: Check if active session user exists
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            String username = (String) session.getAttribute("user");
            String role = (String) session.getAttribute("role");
            Set<String> roles = (role != null) ? Set.of(role) : Set.of();
            return context.notifyContainerAboutLogin(username, roles);
        }

        if (context.isProtected()) {
            return context.responseUnauthorized();
        }

        return context.doNothing();
    }

    private String extractToken(HttpServletRequest request) {
        // 1. Authorization: Bearer <token> header
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }

        // 2. Cookie jwt_token
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt_token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 3. Session attribute jwtToken
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("jwtToken") != null) {
            return (String) session.getAttribute("jwtToken");
        }

        return null;
    }
}
