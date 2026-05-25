package caixa.unittests;

import caixa.dto.SimulacaoConsultaResponseDTO;
import caixa.dto.SimulacaoCriadaResponseDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.exceptions.SimulacaoInvalidaException;
import caixa.model.MemoriaCalculo;
import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import caixa.service.SimulacaoService;
import caixa.service.SimuladorFinanciamentoCalculator;
import caixa.validation.ValidarEntrada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SimulacaoServiceTest {

    private SimulacaoService criarService(SimulacaoRepository repository) {
        return new SimulacaoService(repository, new SimuladorFinanciamentoCalculator(), new ValidarEntrada());
    }

    private ValidarEntrada validarEntrada() {
        return new ValidarEntrada();
    }

    @Test
    void deveCriarSimulacaoComSucessoEPersistirValoresCalculados() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        doAnswer(invocation -> {
            Simulacao simulacao = invocation.getArgument(0);
            simulacao.setId(1L);
            return null;
        }).when(repository).persistAndFlush(any(Simulacao.class));

        SimulacaoCriadaResponseDTO resposta = service.criaSimulacao(new SimulacaoEntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                3
        ));

        ArgumentCaptor<Simulacao> captor = ArgumentCaptor.forClass(Simulacao.class);
        verify(repository).persistAndFlush(captor.capture());

        Simulacao simulacao = captor.getValue();

        assertAll(
                () -> assertEquals(1L, resposta.id()),
                () -> assertEquals(new BigDecimal("1030.30"), resposta.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("30.30"), resposta.valorTotalJuros()),
                () -> assertEquals(3, resposta.memoriaCalculo().size()),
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
                List.of(new MemoriaCalculo(
                        1,
                        new BigDecimal("500.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("510.00")
                ))
        );

        when(repository.findById(10L)).thenReturn(simulacao);

        SimulacaoConsultaResponseDTO resposta = service.consultaPorId(10L);

        assertAll(
                () -> assertEquals(10L, resposta.id()),
                () -> assertEquals(new BigDecimal("500.00"), resposta.valorInicial()),
                () -> assertEquals(new BigDecimal("2.00"), resposta.taxaJuros()),
                () -> assertEquals(1, resposta.prazo()),
                () -> assertEquals(new BigDecimal("510.00"), resposta.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("10.00"), resposta.valorTotalJuros()),
                () -> assertEquals(1, resposta.memoriaCalculo().size())
        );
    }

    @Test
    void deveLancarErroQuandoConsultaNaoEncontrarSimulacao() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        when(repository.findById(99L)).thenReturn(null);

        RuntimeException erro = assertThrows(RuntimeException.class, () -> service.consultaPorId(99L));

        assertEquals("Simulacao com ID 99 nao encontrada!", erro.getMessage());
    }

    @Test
    void deveLancarErroQuandoCriarSimulacaoComEntradaNula() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        assertThrows(NullPointerException.class, () -> service.criaSimulacao(null));

        verify(repository, never()).persistAndFlush(any(Simulacao.class));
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

        verify(repository, never()).persistAndFlush(any(Simulacao.class));
    }

    @Test
    void deveLancarErroQuandoValidaSimulacaoComPrazoZero() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        assertThrows(SimulacaoInvalidaException.class, () -> validarEntrada().validarEntrada(new SimulacaoEntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                0
        )));

        verify(repository, never()).persistAndFlush(any(Simulacao.class));
    }

    @Test
    void deveLancarErroQuandoValidaSimulacaoComPrazoNegativo() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = criarService(repository);

        assertThrows(SimulacaoInvalidaException.class, () -> validarEntrada().validarEntrada(new SimulacaoEntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                -1
        )));

        verify(repository, never()).persistAndFlush(any(Simulacao.class));
    }
}
