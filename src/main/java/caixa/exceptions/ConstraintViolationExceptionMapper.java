package caixa.exceptions;

import io.vertx.core.http.HttpServerRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.stream.Collectors;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Context
    HttpServerRequest request;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String detalhes = exception.getConstraintViolations()
                .stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining("; "));

        return ExceptionMapperSupport.response(
                Response.Status.BAD_REQUEST,
                "VALIDATION_ERROR",
                detalhes,
                request
        );
    }
}
