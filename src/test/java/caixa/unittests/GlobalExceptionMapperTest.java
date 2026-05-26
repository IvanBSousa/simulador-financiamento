package caixa.unittests;

import caixa.dto.ErroResponseDTO;
import caixa.exceptions.GlobalExceptionMapper;
import io.vertx.core.http.HttpServerRequest;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionMapperTest {

    @Test
    void deveCobrirBranchGetPathQuandoRequestNaoForNull() throws Exception {
        GlobalExceptionMapper mapper = new GlobalExceptionMapper();
        HttpServerRequest requestMock = Mockito.mock(HttpServerRequest.class);

        Mockito.when(requestMock.path()).thenReturn("/simulacoes");

        Field requestField = GlobalExceptionMapper.class.getDeclaredField("request");

        requestField.setAccessible(true);
        requestField.set(mapper, requestMock);

        Method method = GlobalExceptionMapper.class.getDeclaredMethod("getPath");
        method.setAccessible(true);
        String result = (String) method.invoke(mapper);

        assertEquals("/simulacoes", result);
    }

    @Test
    void deveCobrirBranchGetPathQuandoRequestForNull() throws Exception {
        GlobalExceptionMapper mapper = new GlobalExceptionMapper();

        Method method = GlobalExceptionMapper.class.getDeclaredMethod("getPath");
        method.setAccessible(true);
        String result = (String) method.invoke(mapper);

        assertEquals("N/A", result);
    }

    @Test
    void deveCobrirMetodoToResponse() throws Exception {
        GlobalExceptionMapper mapper = new GlobalExceptionMapper();
        HttpServerRequest requestMock = Mockito.mock(HttpServerRequest.class);

        Mockito.when(requestMock.path()).thenReturn("/erro");

        Field requestField = GlobalExceptionMapper.class.getDeclaredField("request");
        requestField.setAccessible(true);
        requestField.set(mapper, requestMock);

        RuntimeException exception = new RuntimeException("Erro de teste");

        Response response = mapper.toResponse(exception);

        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertEquals(MediaType.APPLICATION_JSON, response.getMediaType().toString());
        assertInstanceOf(ErroResponseDTO.class, response.getEntity());

        ErroResponseDTO dto = (ErroResponseDTO) response.getEntity();

        assertEquals(400, dto.status());
        assertEquals("BAD_REQUEST", dto.erro());
        assertEquals("Erro de teste", dto.detalhes());;
        assertEquals("/erro", dto.path());;
    }
}