package caixa.unittests;

import caixa.dto.ErroResponseDTO;
import caixa.exceptions.BusinessException;
import caixa.exceptions.GlobalExceptionMapper;
import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionMapperTest {

    private <T> T configurarMapper(T mapper, String path, String accept) throws Exception {
        HttpServerRequest request = mock(HttpServerRequest.class);
        when(request.path()).thenReturn(path);
        setField(mapper, "request", request);

        if (hasField(mapper)) {
            HttpHeaders headers = mock(HttpHeaders.class);
            when(headers.getHeaderString(HttpHeaders.ACCEPT)).thenReturn(accept);
            setField(mapper, "headers", headers);
        }

        return mapper;
    }

    private boolean hasField(Object target) {
        try {
            target.getClass().getDeclaredField("headers");
            return true;
        } catch (NoSuchFieldException exception) {
            return false;
        }
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private void assertErro(Response response, int status, String codigo, String detalhes, String path) {
        ErroResponseDTO erro = (ErroResponseDTO) response.getEntity();

        assertAll(
                () -> assertEquals(status, response.getStatus()),
                () -> assertEquals(codigo, erro.erro()),
                () -> assertEquals(detalhes, erro.detalhes()),
                () -> assertEquals(path, erro.path())
        );
    }

    @Test
    void deveMapearBusinessExceptionComoBadRequest() throws Exception {
        GlobalExceptionMapper mapper = configurarMapper(
                new GlobalExceptionMapper(),
                "/simulacao",
                "application/json"
        );

        Response response = mapper.toResponse(new BusinessException("BAD_REQUEST", "Regra invalida"));

        assertErro(response, 400, "BAD_REQUEST", "Regra invalida", "/simulacao");
    }

    @Test
    void deveMapearNotFoundExceptionComoNotFound() throws Exception {
        GlobalExceptionMapper mapper = configurarMapper(
                new GlobalExceptionMapper(),
                "/simulacao/99",
                "application/json"
        );

        Response response = mapper.toResponse(new caixa.exceptions.NotFoundException("Simulacao nao encontrada"));

        assertErro(response, 404, "NOT_FOUND", "Simulacao nao encontrada", "/simulacao/99");
    }

    @Test
    void deveMapearWebApplicationExceptionComStatusConhecido() throws Exception {
        GlobalExceptionMapper mapper = configurarMapper(
                new GlobalExceptionMapper(),
                "/simulacao",
                "application/json"
        );

        Response response = mapper.toResponse(new BadRequestException("Payload invalido"));

        assertErro(response, 400, "BAD_REQUEST", "Payload invalido", "/simulacao");
    }

    @Test
    void deveMapearWebApplicationExceptionComStatusDesconhecido() throws Exception {
        GlobalExceptionMapper mapper = configurarMapper(
                new GlobalExceptionMapper(),
                "/simulacao",
                "application/json"
        );
        WebApplicationException exception = new WebApplicationException(
                "Erro customizado",
                Response.status(499).build()
        );

        Response response = mapper.toResponse(exception);

        assertErro(response, 499, "HTTP_499", "Erro customizado", "/simulacao");
    }

    @Test
    void devePreservarRespostaHtmlPadraoParaNotFound() throws Exception {
        GlobalExceptionMapper mapper = configurarMapper(
                new GlobalExceptionMapper(),
                "/q/dev",
                "text/html"
        );
        NotFoundException exception = new NotFoundException(Response.status(404).entity("html").build());

        Response response = mapper.toResponse(exception);

        assertAll(
                () -> assertEquals(404, response.getStatus()),
                () -> assertEquals("html", response.getEntity())
        );
    }

    @Test
    void deveMapearErroInterno() throws Exception {
        GlobalExceptionMapper mapper = configurarMapper(
                new GlobalExceptionMapper(),
                "/simulacao",
                "application/json"
        );

        Response response = mapper.toResponse(new RuntimeException("Falha inesperada"));

        assertErro(
                response,
                500,
                "INTERNAL_SERVER_ERROR",
                "Ocorreu um erro interno no servidor.",
                "/simulacao"
        );
    }

    @Test
    void deveUsarPathPadraoQuandoRequestNaoEstiverDisponivel() {
        GlobalExceptionMapper mapper = new GlobalExceptionMapper();

        Response response = mapper.toResponse(new BusinessException("ERRO", "Mensagem"));

        assertErro(response, 400, "ERRO", "Mensagem", "N/A");
    }
}
