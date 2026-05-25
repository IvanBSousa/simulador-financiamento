package caixa.unittests;

import caixa.dto.SimulacaoConsultaResponseDTO;
import caixa.dto.SimulacaoCriadaResponseDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.resource.SimulacaoResource;
import caixa.service.SimulacaoService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SimulacaoResourceTest {

    @Test
    void deveRetornarCreatedAoSimularFinanciamento() {
        SimulacaoService service = mock(SimulacaoService.class);
        SimulacaoResource resource = new SimulacaoResource(service);
        SimulacaoEntradaDTO entrada = new SimulacaoEntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                12
        );
        SimulacaoCriadaResponseDTO dto = new SimulacaoCriadaResponseDTO(
                1L,
                new BigDecimal("1126.83"),
                new BigDecimal("126.83"),
                List.of()
        );

        when(service.criaSimulacao(entrada)).thenReturn(dto);

        Response response = resource.simulaFinanciamento(entrada);

        assertAll(
                () -> assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus()),
                () -> assertSame(dto, response.getEntity())
        );
        verify(service).criaSimulacao(entrada);
    }

    @Test
    void devePropagarErroAoSimularFinanciamentoComFalhaNoService() {
        SimulacaoService service = mock(SimulacaoService.class);
        SimulacaoResource resource = new SimulacaoResource(service);
        SimulacaoEntradaDTO entrada = new SimulacaoEntradaDTO(
                null,
                new BigDecimal("1.00"),
                12
        );

        doThrow(new NullPointerException()).when(service).criaSimulacao(entrada);

        assertThrows(NullPointerException.class, () -> resource.simulaFinanciamento(entrada));
    }

    @Test
    void deveRetornarOkAoConsultarSimulacaoPorId() {
        SimulacaoService service = mock(SimulacaoService.class);
        SimulacaoResource resource = new SimulacaoResource(service);
        SimulacaoConsultaResponseDTO dto = new SimulacaoConsultaResponseDTO(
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

        when(service.consultaPorId(99L)).thenThrow(new RuntimeException("nao encontrado"));

        RuntimeException erro = assertThrows(RuntimeException.class, () -> resource.consultaSimulacaoPorId(99L));

        assertEquals("nao encontrado", erro.getMessage());
    }
}
