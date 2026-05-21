package caixa.unittests;

import caixa.dto.EntradaDTO;
import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.SimulacaoResponseDTO;
import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import caixa.service.SimulacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimulacaoServiceTest {

    private final SimulacaoService simulacaoService = new SimulacaoService(null);

    @SuppressWarnings("unchecked")
    private List<MemoriaCalculoDTO> chamarCalcularMemoria(
            BigDecimal valorInicial,
            BigDecimal taxaMensal,
            int prazo
    ) throws Exception {
        Method metodo = SimulacaoService.class.getDeclaredMethod(
                "calcularMemoria",
                BigDecimal.class,
                BigDecimal.class,
                int.class
        );

        metodo.setAccessible(true);

        return (List<MemoriaCalculoDTO>) metodo.invoke(
                simulacaoService,
                valorInicial,
                taxaMensal,
                prazo
        );
    }

    @Test
    void deveCalcularMemoriaComSucesso() throws Exception {
        List<MemoriaCalculoDTO> resultado = chamarCalcularMemoria(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                3
        );

        assertEquals(3, resultado.size());

        assertAll(
                () -> assertEquals(1, resultado.getFirst().mes()),
                () -> assertEquals(new BigDecimal("1000.00"), resultado.getFirst().saldoInicial()),
                () -> assertEquals(new BigDecimal("10.00"), resultado.getFirst().juroMes()),
                () -> assertEquals(new BigDecimal("1010.00"), resultado.getFirst().saldoFinal()),

                () -> assertEquals(2, resultado.get(1).mes()),
                () -> assertEquals(new BigDecimal("1010.00"), resultado.get(1).saldoInicial()),
                () -> assertEquals(new BigDecimal("10.10"), resultado.get(1).juroMes()),
                () -> assertEquals(new BigDecimal("1020.10"), resultado.get(1).saldoFinal()),

                () -> assertEquals(3, resultado.get(2).mes()),
                () -> assertEquals(new BigDecimal("1020.10"), resultado.get(2).saldoInicial()),
                () -> assertEquals(new BigDecimal("10.20"), resultado.get(2).juroMes()),
                () -> assertEquals(new BigDecimal("1030.30"), resultado.get(2).saldoFinal())
        );
    }

    @Test
    void deveLancarErroQuandoValorInicialForNulo() throws Exception {
        Method metodo = SimulacaoService.class.getDeclaredMethod(
                "calcularMemoria",
                BigDecimal.class,
                BigDecimal.class,
                int.class
        );

        metodo.setAccessible(true);

        InvocationTargetException erro = assertThrows(
                InvocationTargetException.class,
                () -> metodo.invoke(simulacaoService, null, new BigDecimal("0.01"), 12)
        );

        assertInstanceOf(NullPointerException.class, erro.getCause());
    }

    @Test
    void deveLancarErroQuandoTaxaMensalForNula() throws Exception {
        Method metodo = SimulacaoService.class.getDeclaredMethod(
                "calcularMemoria",
                BigDecimal.class,
                BigDecimal.class,
                int.class
        );

        metodo.setAccessible(true);

        InvocationTargetException erro = assertThrows(
                InvocationTargetException.class,
                () -> metodo.invoke(simulacaoService, new BigDecimal("1000.00"), null, 12)
        );

        assertInstanceOf(NullPointerException.class, erro.getCause());
    }

    @Test
    void deveRetornarListaVaziaQuandoPrazoForZero() throws Exception {
        List<MemoriaCalculoDTO> resultado = chamarCalcularMemoria(
                new BigDecimal("1000.00"),
                new BigDecimal("0.01"),
                0
        );

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarListaVaziaQuandoPrazoForNegativo() throws Exception {
        List<MemoriaCalculoDTO> resultado = chamarCalcularMemoria(
                new BigDecimal("1000.00"),
                new BigDecimal("0.01"),
                -1
        );

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveArredondarJurosComHalfUp() throws Exception {
        List<MemoriaCalculoDTO> resultado = chamarCalcularMemoria(
                new BigDecimal("100.50"),
                new BigDecimal("1.00"),
                1
        );

        MemoriaCalculoDTO memoria = resultado.getFirst();

        assertAll(
                () -> assertEquals(1, memoria.mes()),
                () -> assertEquals(new BigDecimal("100.50"), memoria.saldoInicial()),
                () -> assertEquals(new BigDecimal("1.01"), memoria.juroMes()),
                () -> assertEquals(new BigDecimal("101.51"), memoria.saldoFinal())
        );
    }

    @Test
    void deveCriarSimulacaoComSucessoEPersistirValoresCalculados() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = new SimulacaoService(repository);

        service.criaSimulacao(new EntradaDTO(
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
        SimulacaoService service = new SimulacaoService(repository);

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
        SimulacaoService service = new SimulacaoService(repository);

        when(repository.findById(99L)).thenReturn(null);

        RuntimeException erro = assertThrows(RuntimeException.class, () -> service.consultaPorId(99L));

        assertEquals("Simulação com ID 99 não encontrada!", erro.getMessage());
    }

    @Test
    void deveLancarErroQuandoCriarSimulacaoComEntradaNula() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = new SimulacaoService(repository);

        assertThrows(NullPointerException.class, () -> service.criaSimulacao(null));

        verify(repository, never()).persist(any(Simulacao.class));
    }

    @Test
    void deveLancarErroQuandoCriarSimulacaoComPrazoZero() {
        SimulacaoRepository repository = mock(SimulacaoRepository.class);
        SimulacaoService service = new SimulacaoService(repository);

        assertThrows(NoSuchElementException.class, () -> service.criaSimulacao(new EntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                0
        )));

        verify(repository, never()).persist(any(Simulacao.class));
    }
}
