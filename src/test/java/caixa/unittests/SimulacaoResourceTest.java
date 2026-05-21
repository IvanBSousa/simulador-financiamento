package caixa.unittests;

import caixa.dto.SimulacaoEntradaDTO;
import caixa.dto.SimulacaoResponseDTO;
import caixa.resource.SimulacaoResource;
import caixa.service.SimulacaoService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SimulacaoResourceTest {

    @Test
    void deveRetornarCreatedAoSimularFinanciamento() {
        SimulacaoService service = mock(SimulacaoService.class);
        SimulacaoResource resource = new SimulacaoResource(service);
        SimulacaoEntradaDTO entrada = new SimulacaoEntradaDTO(new BigDecimal("1000.00"), new BigDecimal("1.00"), 12);

        Response response = resource.simulaFinanciamento(entrada);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        verify(service).criaSimulacao(entrada);
    }

    @Test
    void devePropagarErroAoSimularFinanciamentoComFalhaNoService() {
        SimulacaoService service = mock(SimulacaoService.class);
        SimulacaoResource resource = new SimulacaoResource(service);
        SimulacaoEntradaDTO entrada = new SimulacaoEntradaDTO(null, new BigDecimal("1.00"), 12);

        doThrow(new NullPointerException()).when(service).criaSimulacao(entrada);

        assertThrows(NullPointerException.class, () -> resource.simulaFinanciamento(entrada));
    }

    @Test
    void deveRetornarOkAoConsultarSimulacaoPorId() {
        SimulacaoService service = mock(SimulacaoService.class);
        SimulacaoResource resource = new SimulacaoResource(service);
        SimulacaoResponseDTO dto = new SimulacaoResponseDTO(
                1L,
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                1,
                new BigDecimal("1010.00"),
                new BigDecimal("10.00"),
                List.of()
        );

        when(service.consultaPorId(1L)).thenReturn(dto);

        Response response = resource.consultaSimulacaoPorId(1L);

        assertAll(
                () -> assertEquals(Response.Status.OK.getStatusCode(), response.getStatus()),
                () -> assertSame(dto, response.getEntity())
        );
    }

    @Test
    void devePropagarErroAoConsultarSimulacaoInexistente() {
        SimulacaoService service = mock(SimulacaoService.class);
        SimulacaoResource resource = new SimulacaoResource(service);

        when(service.consultaPorId(99L)).thenThrow(new RuntimeException("não encontrato"));

        RuntimeException erro = assertThrows(RuntimeException.class, () -> resource.consultaSimulacaoPorId(99L));

        assertEquals("não encontrato", erro.getMessage());
    }
}
