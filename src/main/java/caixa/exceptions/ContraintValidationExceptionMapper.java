package caixa.exceptions;

import caixa.dto.ErroResponseDTO;
import io.vertx.core.http.HttpServerRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ContraintValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Context
    HttpServerRequest request;

    private String getPath() {
        return (request != null) ? request.path() : "N/A";
    }

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String mensagem = exception.getConstraintViolations().stream()
                .findFirst()
                .map(ConstraintViolation::getMessage)
                .orElse("Payload inválido");
        ErroResponseDTO erroResponse = new ErroResponseDTO(
                Response.Status.BAD_REQUEST.getStatusCode(),
                "BAD_REQUEST",
                mensagem,
                getPath()
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(erroResponse)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

