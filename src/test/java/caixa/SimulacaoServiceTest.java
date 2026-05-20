package caixa;

import caixa.dto.MemoriaCalculoDTO;
import caixa.service.SimulacaoService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
                new BigDecimal("0.01"),
                3
        );

        assertEquals(3, resultado.size());

        assertAll(
                () -> assertEquals(1, resultado.get(0).mes()),
                () -> assertEquals(new BigDecimal("1000.00"), resultado.get(0).saldoInicial()),
                () -> assertEquals(new BigDecimal("10.00"), resultado.get(0).juroMes()),
                () -> assertEquals(new BigDecimal("1010.00"), resultado.get(0).saldoFinal()),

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
                new BigDecimal("0.01"),
                1
        );

        MemoriaCalculoDTO memoria = resultado.get(0);

        assertAll(
                () -> assertEquals(1, memoria.mes()),
                () -> assertEquals(new BigDecimal("100.50"), memoria.saldoInicial()),
                () -> assertEquals(new BigDecimal("1.01"), memoria.juroMes()),
                () -> assertEquals(new BigDecimal("101.51"), memoria.saldoFinal())
        );
    }
}