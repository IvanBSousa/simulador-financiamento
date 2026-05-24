package caixa.exceptions;

import caixa.dto.ErroResponseDTO;
import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.core.Response;

import java.util.Objects;

final class ExceptionMapperSupport {

    private ExceptionMapperSupport() {
    }

    static String path(HttpServerRequest request) {
        return request != null ? request.path() : "N/A";
    }

    static Response response(Response.Status status, String codigo, String detalhes, HttpServerRequest request) {
        return Response.status(status)
                .entity(new ErroResponseDTO(status.getStatusCode(), codigo, detalhes, path(request)))
                .build();
    }

    static Response response(int status, String codigo, String detalhes, HttpServerRequest request) {
        return Response.status(status)
                .entity(new ErroResponseDTO(status, codigo, detalhes, path(request)))
                .build();
    }

    static Response.Status status(BusinessException exception) {
        Objects.requireNonNull(exception, "exception");
        if (exception instanceof NotFoundException) {
            return Response.Status.NOT_FOUND;
        }
        return Response.Status.BAD_REQUEST;
    }
}
