package caixa.exceptions;

import caixa.dto.ErroResponseDTO;
import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    @Context
    HttpServerRequest request;

    private String getPath() {
        return (request != null) ? request.path() : "N/A";
    }

    @Override
    public Response toResponse(NotFoundException exception) {
        ErroResponseDTO erroResponse = new ErroResponseDTO(
                Response.Status.NOT_FOUND.getStatusCode(),
                "NOT_FOUND",
                exception.getMessage(),
                getPath()
        );

        return Response.status(Response.Status.NOT_FOUND)
                .entity(erroResponse)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}