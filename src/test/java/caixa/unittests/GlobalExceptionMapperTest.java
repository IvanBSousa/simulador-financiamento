package caixa.unittests;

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
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionMapperTest {

    private GlobalExceptionMapper criarMapper(String path, String accept) throws Exception {
        GlobalExceptionMapper mapper = new GlobalExceptionMapper();

        HttpServerRequest request = mock(HttpServerRequest.class);
        when(request.path()).thenReturn(path);
        setField(mapper, "request", request);

        HttpHeaders headers = mock(HttpHeaders.class);
        when(headers.getHeaderString(HttpHeaders.ACCEPT)).thenReturn(accept);
        setField(mapper, "headers", headers);

        return mapper;
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private Object getValue(Object entity, String methodName) throws Exception {
        Method method = entity.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        return method.invoke(entity);
    }

    private void assertErro(Response response, int status, String codigo, String detalhes, String path) throws Exception {
        assertAll(
                () -> assertEquals(status, response.getStatus()),
                () -> assertEquals(codigo, getValue(response.getEntity(), "codigo")),
                () -> assertEquals(detalhes, getValue(response.getEntity(), "detalhes")),
                () -> assertEquals(path, getValue(response.getEntity(), "path"))
        );
    }

    @Test
    void deveMapearBusinessExceptionComoBadRequest() throws Exception {
        GlobalExceptionMapper mapper = criarMapper("/simulacao", "application/json");

        Response response = mapper.toResponse(new BusinessException("REGRA_INVALIDA", "Regra inválida"));

        assertErro(response, 400, "REGRA_INVALIDA", "Regra inválida", "/simulacao");
    }

    @Test
    void deveMapearNotFoundExceptionComoNotFound() throws Exception {
        GlobalExceptionMapper mapper = criarMapper("/simulacao/99", "application/json");

        Response response = mapper.toResponse(new caixa.exceptions.NotFoundException("Simulação não encontrada"));

        assertErro(response, 404, "NOT_FOUND", "Simulação não encontrada", "/simulacao/99");
    }

    @Test
    void deveMapearWebApplicationExceptionComStatusConhecido() throws Exception {
        GlobalExceptionMapper mapper = criarMapper("/simulacao", "application/json");

        Response response = mapper.toResponse(new BadRequestException("Payload inválido"));

        assertErro(response, 400, "BAD_REQUEST", "Payload inválido", "/simulacao");
    }

    @Test
    void deveMapearWebApplicationExceptionComStatusDesconhecido() throws Exception {
        GlobalExceptionMapper mapper = criarMapper("/simulacao", "application/json");
        WebApplicationException exception = new WebApplicationException(
                "Erro customizado",
                Response.status(499).build()
        );

        Response response = mapper.toResponse(exception);

        assertErro(response, 499, "HTTP_499", "Erro customizado", "/simulacao");
    }

    @Test
    void devePreservarRespostaHtmlPadraoParaNotFound() throws Exception {
        GlobalExceptionMapper mapper = criarMapper("/q/dev", "text/html");
        NotFoundException exception = new NotFoundException(Response.status(404).entity("html").build());

        Response response = mapper.toResponse(exception);

        assertAll(
                () -> assertEquals(404, response.getStatus()),
                () -> assertEquals("html", response.getEntity())
        );
    }

    @Test
    void deveMapearErroInterno() throws Exception {
        GlobalExceptionMapper mapper = criarMapper("/simulacao", "application/json");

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
    void deveUsarPathPadraoQuandoRequestNaoEstiverDisponivel() throws Exception {
        GlobalExceptionMapper mapper = new GlobalExceptionMapper();

        Response response = mapper.toResponse(new BusinessException("ERRO", "Mensagem"));

        assertErro(response, 400, "ERRO", "Mensagem", "N/A");
    }
}
