package caixa.exceptions;

import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import caixa.dto.ErroResponseDTO;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Context
    HttpServerRequest request;

    private String getPath() {
        return (request != null) ? request.path() : "N/A";
    }

    @Override
    public Response toResponse(Throwable exception) {

        if (exception instanceof BusinessException businessException) {
            return buildResponse(
                    getStatus(businessException),
                    businessException.getCodigo(),
                    businessException.getMessage()
            );
        }

        if (exception instanceof WebApplicationException webApplicationException) {
            return buildResponse(
                    webApplicationException.getResponse().getStatus(),
                    webApplicationException.getResponse().getStatusInfo().getReasonPhrase(),
                    webApplicationException.getMessage()
            );
        }

        WebApplicationException webexception = new  WebApplicationException();
        return buildResponse(
                webexception.getResponse().getStatus(),
                webexception.getResponse().getStatusInfo().getReasonPhrase(),
                webexception.getMessage()
        );
    }

    private Response buildResponse(Response.Status status, String codigo, String detalhes) {
        return Response.status(status)
                .entity(new ErroResponseDTO(
                        status.getStatusCode(),
                        codigo,
                        detalhes,
                        getPath()
                ))
                .build();
    }

    private Response buildResponse(int status, String codigo, String detalhes) {
        return Response.status(status)
                .entity(new ErroResponseDTO(
                        status,
                        codigo,
                        detalhes,
                        getPath()
                ))
                .build();
    }

    private Response.Status getStatus(BusinessException exception) {
        if (exception instanceof NotFoundException) {
            return Response.Status.NOT_FOUND;
        }
        return Response.Status.BAD_REQUEST;
    }
}
