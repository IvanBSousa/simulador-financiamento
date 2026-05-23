package caixa.exceptions;

import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {

    @Context
    HttpServerRequest request;

    @Override
    public Response toResponse(BusinessException exception) {
        return ExceptionMapperSupport.response(
                ExceptionMapperSupport.status(exception),
                exception.getCodigo(),
                exception.getMessage(),
                request
        );
    }
}
