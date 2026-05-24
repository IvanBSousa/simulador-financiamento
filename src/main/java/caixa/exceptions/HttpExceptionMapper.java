//package caixa.exceptions;
//
//import io.vertx.core.http.HttpServerRequest;
//import jakarta.ws.rs.WebApplicationException;
//import jakarta.ws.rs.core.Context;
//import jakarta.ws.rs.core.HttpHeaders;
//import jakarta.ws.rs.core.Response;
//import jakarta.ws.rs.ext.ExceptionMapper;
//import jakarta.ws.rs.ext.Provider;
//
//@Provider
//public class HttpExceptionMapper implements ExceptionMapper<WebApplicationException> {
//
//    @Context
//    HttpServerRequest request;
//
//    @Context
//    HttpHeaders headers;
//
//    @Override
//    public Response toResponse(WebApplicationException exception) {
//        if (shouldPreserveDefaultHtmlResponse(exception)) {
//            return exception.getResponse();
//        }
//
//        Response response = exception.getResponse();
//        int statusCode = response != null ? response.getStatus() : 500;
//        Response.Status status = Response.Status.fromStatusCode(statusCode);
//        String mensagem = exception.getMessage();
//
//        if (mensagem == null || mensagem.isBlank()) {
//            mensagem = status != null ? status.getReasonPhrase() : "Erro HTTP";
//        }
//
//        return ExceptionMapperSupport.response(statusCode, String.valueOf(statusCode), mensagem, request);
//    }
//
//    private boolean shouldPreserveDefaultHtmlResponse(WebApplicationException exception) {
//        Response response = exception.getResponse();
//        int status = response != null ? response.getStatus() : 500;
//        String accept = headers != null ? headers.getHeaderString(HttpHeaders.ACCEPT) : null;
//
//        return status == 404 && accept != null && accept.contains("text/html");
//    }
//
////    private String codigo(int statusCode) {
////        return switch (statusCode) {
////            //case 400 -> "BAD_REQUEST";
////            case 401 -> "UNAUTHORIZED";
////            case 403 -> "FORBIDDEN";
////            case 404 -> "NOT_FOUND";
////            case 405 -> "METHOD_NOT_ALLOWED";
////            case 406 -> "NOT_ACCEPTABLE";
////            case 415 -> "UNSUPPORTED_MEDIA_TYPE";
////            case 429 -> "TOO_MANY_REQUESTS";
////            default -> "HTTP_" + statusCode;
////        };
////    }
//}
