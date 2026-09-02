package com.globaltrade.scm.web.exception.mapper;

import com.globaltrade.scm.web.dto.ErrorResponse;
import com.globaltrade.scm.web.exception.InvalidCredentialsException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidCredentialsExceptionMapper implements ExceptionMapper<InvalidCredentialsException> {

    @Override
    public Response toResponse(InvalidCredentialsException exception) {
        ErrorResponse unauthorized = ErrorResponse.of(
                "unauthorized",
                exception.getMessage(),
                Response.Status.UNAUTHORIZED.getStatusCode()
        );

        return Response.status(Response.Status.UNAUTHORIZED)
                .type(MediaType.APPLICATION_JSON)
                .entity(unauthorized)
                .build();
    }
}
