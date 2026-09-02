package com.globaltrade.scm.web.api;

import com.globaltrade.scm.ejb.entity.RefreshToken;
import com.globaltrade.scm.ejb.service.LoginService;
import com.globaltrade.scm.ejb.service.RefreshTokenService;
import com.globaltrade.scm.web.exception.InvalidCredentialsException;
import com.globaltrade.scm.web.util.JWTUtil;
import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStoreHandler;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private IdentityStoreHandler identityStoreHandler;

    @EJB
    private RefreshTokenService refreshTokenService;

    @EJB
    private LoginService loginService;

    public record LoginRequest(String username, String password) {}

    @Path("/login")
    @POST
    @Transactional(
            rollbackOn = {Exception.class},
            dontRollbackOn = {IllegalCallerException.class}
    )
    public Response login(LoginRequest request) {

        if (request == null || request.username() == null || request.password() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of(
                            "error", "Missing username and password"
                    )).build();
        }

        boolean isValid = false;
        String principalName = request.username();
        Set<String> groups = Set.of();

        if (identityStoreHandler != null) {
            try {
                UsernamePasswordCredential credential = new UsernamePasswordCredential(request.username(), request.password());
                CredentialValidationResult result = identityStoreHandler.validate(credential);
                if (result.getStatus() == CredentialValidationResult.Status.VALID) {
                    isValid = true;
                    principalName = result.getCallerPrincipal().getName();
                    groups = result.getCallerGroups();
                }
            } catch (Exception ignored) {}
        }

        if (!isValid && loginService != null && loginService.validate(request.username(), request.password())) {
            isValid = true;
            principalName = request.username();
            groups = loginService.getRoles(request.username());
        }

        if (isValid) {
            String token = JWTUtil.generateToken(principalName, groups);
            RefreshToken refreshToken = refreshTokenService.create(principalName);

            return Response.status(Response.Status.OK).entity(Map.of(
                    "accessToken", token,
                    "refreshToken", refreshToken.getToken(),
                    "username", principalName,
                    "roles", groups
            )).build();
        } else {
            throw new InvalidCredentialsException("Invalid username or password");
        }
    }

    public record RefreshRequest(String refreshToken) {}

    @POST
    @Path("/refresh")
    public Response refresh(RefreshRequest request) {
        if (request == null || request.refreshToken() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Missing refresh token"))
                    .build();
        }

        Optional<RefreshToken> tokenOptional = refreshTokenService.findValid(request.refreshToken());
        if (tokenOptional.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of(
                            "error", "Invalid or expired refresh token"
                    )).build();
        }

        RefreshToken oldToken = tokenOptional.get();
        String username = oldToken.getUsername();

        refreshTokenService.deleteToken(oldToken.getToken());
        RefreshToken refreshToken = refreshTokenService.create(username);

        Set<String> roles = loginService.getRoles(username);
        String token = JWTUtil.generateToken(username, roles);

        return Response.status(Response.Status.OK).entity(Map.of(
                        "accessToken", token,
                        "refreshToken", refreshToken.getToken(),
                        "username", username,
                        "roles", roles))
                .build();
    }

    @POST
    @Path("/logout")
    public Response logout(RefreshRequest request) {
        if (request != null && request.refreshToken() != null) {
            refreshTokenService.deleteToken(request.refreshToken());
        }
        return Response.status(Response.Status.OK)
                .entity(Map.of("message", "Logged out"))
                .build();
    }
}
