//package caixa.unittests;
//
//import caixa.dto.ErroResponseDTO;
//import caixa.exceptions.BusinessException;
//import caixa.exceptions.GlobalExceptionMapper;
//import io.vertx.core.http.HttpServerRequest;
//import jakarta.ws.rs.BadRequestException;
//import jakarta.ws.rs.NotFoundException;
//import jakarta.ws.rs.WebApplicationException;
//import jakarta.ws.rs.core.HttpHeaders;
//import jakarta.ws.rs.core.Response;
//import org.junit.jupiter.api.Test;
//
//import java.lang.reflect.Field;
//
//import static org.junit.jupiter.api.Assertions.assertAll;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//
//class ExceptionMapperTest {
//
//    private <T> T configurarMapper(T mapper, String path, String accept) throws Exception {
//        HttpServerRequest request = mock(HttpServerRequest.class);
//        when(request.path()).thenReturn(path);
//        setField(mapper, "request", request);
//
//        if (hasField(mapper)) {
//            HttpHeaders headers = mock(HttpHeaders.class);
//            when(headers.getHeaderString(HttpHeaders.ACCEPT)).thenReturn(accept);
//            setField(mapper, "headers", headers);
//        }
//
//        return mapper;
//    }
//
//    private boolean hasField(Object target) {
//        try {
//            target.getClass().getDeclaredField("headers");
//            return true;
//        } catch (NoSuchFieldException exception) {
//            return false;
//        }
//    }
//
//    private void setField(Object target, String fieldName, Object value) throws Exception {
//        Field field = target.getClass().getDeclaredField(fieldName);
//        field.setAccessible(true);
//        field.set(target, value);
//    }
//
//    private void assertErro(Response response, int status, String codigo, String detalhes, String path) {
//        ErroResponseDTO erro = (ErroResponseDTO) response.getEntity();
//
//        assertAll(
//                () -> assertEquals(status, response.getStatus()),
//                () -> assertEquals(codigo, erro.erro()),
//                () -> assertEquals(detalhes, erro.detalhes()),
//                () -> assertEquals(path, erro.path())
//        );
//    }
//
//    @Test
//    void deveMapearBusinessExceptionComoSimulacaoInvalida() throws Exception {
//        GlobalExceptionMapper mapper = configurarMapper(
//                new GlobalExceptionMapper(),
//                "/simulacoes",
//                "application/json"
//        );
//
//        Response response = mapper.toResponse(new BusinessException("SIMULACAO_INVALIDA", "Regra invalida"));
//
//        assertErro(response, 400, "SIMULACAO_INVALIDA", "Regra invalida", "/simulacoes");
//    }
//
//    @Test
//    void deveMapearNotFoundExceptionComoNotFound() throws Exception {
//        GlobalExceptionMapper mapper = configurarMapper(
//                new GlobalExceptionMapper(),
//                "/simulacoes/99",
//                "application/json"
//        );
//
//        Response response = mapper.toResponse(new caixa.exceptions.NotFoundException("Simulacao nao encontrada"));
//
//        assertErro(response, 404, "NOT_FOUND", "Simulacao nao encontrada", "/simulacoes/99");
//    }
//
//    @Test
//    void deveMapearWebApplicationExceptionComStatusConhecido() throws Exception {
//        GlobalExceptionMapper mapper = configurarMapper(
//                new GlobalExceptionMapper(),
//                "/simulacoes",
//                "application/json"
//        );
//
//        Response response = mapper.toResponse(new BadRequestException("Payload invalido"));
//
//        assertErro(response, 400, "SIMULACAO_INVALIDA", "Payload invalido", "/simulacoes");
//    }
//
//    @Test
//    void deveMapearWebApplicationExceptionComStatusDesconhecido() throws Exception {
//        GlobalExceptionMapper mapper = configurarMapper(
//                new GlobalExceptionMapper(),
//                "/simulacoes",
//                "application/json"
//        );
//        WebApplicationException exception = new WebApplicationException(
//                "Erro customizado",
//                Response.status(499).build()
//        );
//
//        Response response = mapper.toResponse(exception);
//
//        assertErro(response, 499, "HTTP_499", "Erro customizado", "/simulacoes");
//    }
//
//    @Test
//    void devePreservarRespostaHtmlPadraoParaNotFound() throws Exception {
//        GlobalExceptionMapper mapper = configurarMapper(
//                new GlobalExceptionMapper(),
//                "/q/dev",
//                "text/html"
//        );
//        NotFoundException exception = new NotFoundException(Response.status(404).entity("html").build());
//
//        Response response = mapper.toResponse(exception);
//
//        assertAll(
//                () -> assertEquals(404, response.getStatus()),
//                () -> assertEquals("html", response.getEntity())
//        );
//    }
//
//    @Test
//    void deveMapearErroInterno() throws Exception {
//        GlobalExceptionMapper mapper = configurarMapper(
//                new GlobalExceptionMapper(),
//                "/simulacoes",
//                "application/json"
//        );
//
//        Response response = mapper.toResponse(new RuntimeException("Falha inesperada"));
//
//        assertErro(
//                response,
//                500,
//                "INTERNAL_SERVER_ERROR",
//                "Ocorreu um erro interno no servidor.",
//                "/simulacoes"
//        );
//    }
//
//    @Test
//    void deveUsarPathPadraoQuandoRequestNaoEstiverDisponivel() {
//        GlobalExceptionMapper mapper = new GlobalExceptionMapper();
//
//        Response response = mapper.toResponse(new BusinessException("ERRO", "Mensagem"));
//
//        assertErro(response, 400, "ERRO", "Mensagem", "N/A");
//    }
//}

package caixa.unittests;

import caixa.dto.ErroResponseDTO;
import caixa.exceptions.BusinessException;
import caixa.exceptions.GlobalExceptionMapper;
import caixa.exceptions.NotFoundException;
import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class GlobalExceptionMapperTest {

    private GlobalExceptionMapper mapper;

    //private HttpHeaders headers;

    @BeforeEach
    void setup() throws Exception {
        mapper = new GlobalExceptionMapper();

        HttpServerRequest request = Mockito.mock(HttpServerRequest.class);
        //headers = Mockito.mock(HttpHeaders.class);

        injectField(request);
        //injectField("headers", headers);

        when(request.path()).thenReturn("/api/simulacoes");
    }

    private void injectField(Object value) throws Exception {
        Field field = GlobalExceptionMapper.class.getDeclaredField("request");
        field.setAccessible(true);
        field.set(mapper, value);
    }

    private ErroResponseDTO getEntity(Response response) {
        return (ErroResponseDTO) response.getEntity();
    }

    @Nested
    @DisplayName("BusinessException")
    class BusinessExceptionTests {

        @Test
        @DisplayName("Deve retornar 400 para BusinessException comum")
        void shouldReturnBadRequestForBusinessException() {

            BusinessException exception =
                    new BusinessException("CODIGO_TESTE", "Mensagem de erro");

            Response response = mapper.toResponse(exception);

            assertEquals(400, response.getStatus());

            ErroResponseDTO dto = getEntity(response);

            assertEquals(400, dto.status());
            assertEquals("CODIGO_TESTE", dto.erro());
            assertEquals("Mensagem de erro", dto.detalhes());
            assertEquals("/api/simulacoes", dto.path());
        }

        @Test
        @DisplayName("Deve retornar 404 para NotFoundException customizada")
        void shouldReturnNotFoundForCustomNotFoundException() {

            NotFoundException exception =
                    new NotFoundException(
                            "Recurso não encontrado"
                    );

            Response response = mapper.toResponse(exception);

            assertEquals(404, response.getStatus());

            ErroResponseDTO dto = getEntity(response);

            assertEquals(404, dto.status());
            assertEquals("NOT_FOUND", dto.erro());
            assertEquals("Recurso não encontrado", dto.detalhes());
            assertEquals("/api/simulacoes", dto.path());
        }


    }







    @Nested
    @DisplayName("Throwable genérico")
    class GenericThrowableTests {

        @Test
        @DisplayName("Deve retornar 500 para exceção genérica")
        void shouldReturnInternalServerError() {

            WebApplicationException webException =
                    new WebApplicationException("HTTP 500 Internal Server Error");

            Response response = mapper.toResponse(webException);

            assertEquals(500, response.getStatus());

            ErroResponseDTO dto = getEntity(response);

            assertEquals(500, dto.status());
            assertEquals("Internal Server Error", dto.erro());
            assertEquals("HTTP 500 Internal Server Error", dto.detalhes());
            assertEquals("/api/simulacoes", dto.path());
        }

        @Test
        void deveCobrirBranchWebApplicationExceptionBadRequest() {

            WebApplicationException exception =
                    new WebApplicationException(
                            "Erro de requisição",
                            Response.Status.BAD_REQUEST
                    );

            Response response = mapper.toResponse(exception);

            assertNotNull(response);

            assertEquals(400, response.getStatus());

            ErroResponseDTO dto =
                    (ErroResponseDTO) response.getEntity();

            assertEquals(400, dto.status());
            assertEquals("Bad Request", dto.erro());
            assertEquals("Erro de requisição", dto.detalhes());
            assertEquals("/api/simulacoes", dto.path());
        }

        @Test
        void deveCobrirBranchWebApplicationExceptionNotFound() {

            WebApplicationException exception =
                    new WebApplicationException(
                            "Recurso não encontrado",
                            Response.Status.NOT_FOUND
                    );

            Response response = mapper.toResponse(exception);

            assertNotNull(response);

            assertEquals(404, response.getStatus());

            ErroResponseDTO dto =
                    (ErroResponseDTO) response.getEntity();

            assertEquals(404, dto.status());
            assertEquals("Not Found", dto.erro());
            assertEquals("Recurso não encontrado", dto.detalhes());
            assertEquals("/api/simulacoes", dto.path());
        }

        @Test
        void deveCobrirBranchDefaultComThrowableGenerico() {

            Throwable exception = new RuntimeException("Erro interno");

            Response response = mapper.toResponse(exception);

            assertNotNull(response);

            assertEquals(500, response.getStatus());

            ErroResponseDTO dto =
                    (ErroResponseDTO) response.getEntity();

            assertEquals(500, dto.status());
            assertEquals("Internal Server Error", dto.erro());

            assertNotNull(dto.detalhes());

            assertEquals("/api/simulacoes", dto.path());
        }

        @Test
        void deveCobrirBranchWebApplicationExceptionComRequestNull() {

            mapper = new GlobalExceptionMapper();

            WebApplicationException exception =
                    new WebApplicationException(
                            "Erro sem request",
                            Response.Status.BAD_REQUEST
                    );

            Response response = mapper.toResponse(exception);

            assertNotNull(response);

            ErroResponseDTO dto =
                    (ErroResponseDTO) response.getEntity();

            assertEquals("N/A", dto.path());
        }



        //////////////////////////////////////////////////////////////
        @Test
        void deveCobrirBranchBusinessExceptionBadRequest() throws Exception {

            BusinessException exception =
                    new BusinessException("COD001", "Erro de negócio");

            Response response = mapper.toResponse(exception);

            assertNotNull(response);

            assertEquals(400, response.getStatus());

            ErroResponseDTO dto =
                    (ErroResponseDTO) response.getEntity();

            assertEquals(400, dto.status());
            assertEquals("COD001", dto.erro());
            assertEquals("Erro de negócio", dto.detalhes());
            assertEquals("/api/simulacoes", dto.path());
        }

        @Test
        void deveCobrirBranchNotFoundException() {

            NotFoundException exception =
                    new NotFoundException("Não encontrado");

            Response response = mapper.toResponse(exception);

            assertNotNull(response);

            assertEquals(404, response.getStatus());

            ErroResponseDTO dto =
                    (ErroResponseDTO) response.getEntity();

            assertEquals(404, dto.status());
            assertEquals("NOT_FOUND", dto.erro());
            assertEquals("Não encontrado", dto.detalhes());
        }


    }





    @Nested
    @DisplayName("Cenários de borda")
    class EdgeCasesTests {

        @Test
        @DisplayName("Deve retornar N/A quando request for null")
        void shouldReturnNAWhenRequestIsNull() throws Exception {

            injectField(null);

            RuntimeException exception =
                    new RuntimeException("Erro");

            Response response = mapper.toResponse(exception);

            ErroResponseDTO dto = getEntity(response);

            assertEquals("N/A", dto.path());
        }

    }
}