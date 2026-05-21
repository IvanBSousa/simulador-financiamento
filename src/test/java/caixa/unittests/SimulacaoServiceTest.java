package caixa.unittests;

import caixa.dto.SimulacaoEntradaDTO;
import caixa.dto.SimulacaoResponseDTO;
import caixa.exceptions.SimulacaoInvalidaException;
import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import caixa.service.SimulacaoService;
import caixa.service.SimuladorFinanciamentoCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimulacaoServiceTest {

    private SimulacaoService criarService(SimulacaoRepository repository) {
        return new SimulacaoService(repository, new SimuladorFinanciamentoCalculator());
    }

    @Test
    void deveCriarSimulacaoComSucessoEPersistirValoresCalculados() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        service.criaSimulacao(new SimulacaoEntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                3
        ));

        ArgumentCaptor<Simulacao> captor = ArgumentCaptor.forClass(Simulacao.class);
        verify(repository).persist(captor.capture());

        Simulacao simulacao = captor.getValue();

        assertAll(
                () -> assertEquals(new BigDecimal("1000.00"), simulacao.getValorInicial()),
                () -> assertEquals(new BigDecimal("1.00"), simulacao.getTaxaJurosMensal()),
                () -> assertEquals(3, simulacao.getPrazoMeses()),
                () -> assertEquals(new BigDecimal("1030.30"), simulacao.getValorTotalFinal()),
                () -> assertEquals(new BigDecimal("30.30"), simulacao.getValorTotalJuros()),
                () -> assertEquals(3, simulacao.getMemoriaCalculo().size()),
                () -> assertEquals(new BigDecimal("10.00"), simulacao.getMemoriaCalculo().getFirst().getJuroMes()),
                () -> assertEquals(new BigDecimal("1030.30"), simulacao.getMemoriaCalculo().getLast().getSaldoFinal())
        );
    }

    @Test
    void deveConsultarSimulacaoPorIdComSucesso() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        Simulacao simulacao = new Simulacao(
                10L,
                new BigDecimal("500.00"),
                new BigDecimal("2.00"),
                1,
                new BigDecimal("510.00"),
                new BigDecimal("10.00"),
                List.of(new caixa.model.MemoriaCalculo(
                        1,
                        new BigDecimal("500.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("510.00")
                ))
        );

        when(repository.findById(10L)).thenReturn(simulacao);

        SimulacaoResponseDTO resposta = service.consultaPorId(10L);

        assertAll(
                () -> assertEquals(10L, resposta.id()),
                () -> assertEquals(new BigDecimal("500.00"), resposta.valorInicial()),
                () -> assertEquals(new BigDecimal("2.00"), resposta.taxaJuros()),
                () -> assertEquals(1, resposta.prazo()),
                () -> assertEquals(new BigDecimal("510.00"), resposta.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("10.00"), resposta.valorTotalJuros()),
                () -> assertEquals(1, resposta.memoriaCalculoDTO().size())
        );
    }

    @Test
    void deveLancarErroQuandoConsultaNaoEncontrarSimulacao() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        when(repository.findById(99L)).thenReturn(null);

        RuntimeException erro = assertThrows(RuntimeException.class, () -> service.consultaPorId(99L));

        assertEquals("Simulação com ID 99 não encontrada!", erro.getMessage());
    }

    @Test
    void deveLancarErroQuandoCriarSimulacaoComEntradaNula() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        assertThrows(NullPointerException.class, () -> service.criaSimulacao(null));

        verify(repository, never()).persist(any(Simulacao.class));
    }

    @Test
    void deveLancarErroQuandoCriarSimulacaoComPrazoZero() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        assertThrows(SimulacaoInvalidaException.class, () -> service.criaSimulacao(new SimulacaoEntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                0
        )));

        verify(repository, never()).persist(any(Simulacao.class));
    }
}
