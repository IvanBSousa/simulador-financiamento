//package caixa.exceptions;
//
//import io.vertx.core.http.HttpServerRequest;
//import jakarta.ws.rs.core.Context;
//import jakarta.ws.rs.core.Response;
//import jakarta.ws.rs.ext.ExceptionMapper;
//import jakarta.ws.rs.ext.Provider;
//
//@Provider
//public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
//
//    @Context
//    HttpServerRequest request;
//
//    @Override
//    public Response toResponse(Throwable exception) {
//        return ExceptionMapperSupport.response(
//                Response.Status.INTERNAL_SERVER_ERROR,
//                "INTERNAL_SERVER_ERROR",
//                "Ocorreu um erro interno no servidor.",
//                request
//        );
//    }
//}
