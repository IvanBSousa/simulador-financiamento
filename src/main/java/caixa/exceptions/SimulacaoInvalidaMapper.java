package caixa.exceptions;

import io.vertx.core.http.HttpServerRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class SimulacaoInvalidaMapper implements ExceptionMapper<ConstraintViolationException> {

    @Context
    HttpServerRequest request;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        return ExceptionMapperSupport.response(
                400,
                "SIMULACAO_INVALIDA",
                exception.getMessage(),
                request
        );
    }
}
