package caixa.unittests;

import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.ResultadoCalculoDTO;
import caixa.exceptions.SimulacaoInvalidaException;
import caixa.service.SimuladorFinanciamentoCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimuladorFinanciamentoCalculatorTest {

    private final SimuladorFinanciamentoCalculator calculator = new SimuladorFinanciamentoCalculator();

    @Test
    void deveCalcularResultadoDaSimulacaoComSucesso() {
        ResultadoCalculoDTO resultado = calculator.calcular(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                3
        );

        List<MemoriaCalculoDTO> memoria = resultado.memoriaCalculo();

        assertAll(
                () -> assertEquals(new BigDecimal("1030.30"), resultado.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("30.30"), resultado.valorTotalJuros()),
                () -> assertEquals(3, memoria.size()),

                () -> assertEquals(1, memoria.getFirst().mes()),
                () -> assertEquals(new BigDecimal("1000.00"), memoria.getFirst().saldoInicial()),
                () -> assertEquals(new BigDecimal("10.00"), memoria.getFirst().juroMes()),
                () -> assertEquals(new BigDecimal("1010.00"), memoria.getFirst().saldoFinal()),

                () -> assertEquals(2, memoria.get(1).mes()),
                () -> assertEquals(new BigDecimal("1010.00"), memoria.get(1).saldoInicial()),
                () -> assertEquals(new BigDecimal("10.10"), memoria.get(1).juroMes()),
                () -> assertEquals(new BigDecimal("1020.10"), memoria.get(1).saldoFinal()),

                () -> assertEquals(3, memoria.get(2).mes()),
                () -> assertEquals(new BigDecimal("1020.10"), memoria.get(2).saldoInicial()),
                () -> assertEquals(new BigDecimal("10.20"), memoria.get(2).juroMes()),
                () -> assertEquals(new BigDecimal("1030.30"), memoria.get(2).saldoFinal())
        );
    }

    @Test
    void deveArredondarJurosComHalfUp() {
        ResultadoCalculoDTO resultado = calculator.calcular(
                new BigDecimal("100.50"),
                new BigDecimal("1.00"),
                1
        );

        MemoriaCalculoDTO memoria = resultado.memoriaCalculo().getFirst();

        assertAll(
                () -> assertEquals(new BigDecimal("101.51"), resultado.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("1.01"), resultado.valorTotalJuros()),
                () -> assertEquals(1, memoria.mes()),
                () -> assertEquals(new BigDecimal("100.50"), memoria.saldoInicial()),
                () -> assertEquals(new BigDecimal("1.01"), memoria.juroMes()),
                () -> assertEquals(new BigDecimal("101.51"), memoria.saldoFinal())
        );
    }

    @Test
    void deveLancarErroQuandoValorInicialForNulo() {
        assertThrows(NullPointerException.class, () -> calculator.calcular(
                null,
                new BigDecimal("1.00"),
                12
        ));
    }

    @Test
    void deveLancarErroQuandoTaxaMensalForNula() {
        assertThrows(NullPointerException.class, () -> calculator.calcular(
                new BigDecimal("1000.00"),
                null,
                12
        ));
    }

//    @Test
//    void deveLancarErroQuandoPrazoForZero() {
//        SimulacaoInvalidaException erro = assertThrows(SimulacaoInvalidaException.class, () -> calculator.calcular(
//                new BigDecimal("1000.00"),
//                new BigDecimal("1.00"),
//                0
//        ));
//
//        assertAll(
//                () -> assertEquals("SIMULACAO_INVALIDA", erro.getCodigo()),
//                () -> assertEquals("O prazo minimo e 1.", erro.getMessage())
//        );
//    }
//
//    @Test
//    void deveLancarErroQuandoPrazoForNegativo() {
//        SimulacaoInvalidaException erro = assertThrows(SimulacaoInvalidaException.class, () -> calculator.calcular(
//                new BigDecimal("1000.00"),
//                new BigDecimal("1.00"),
//                -1
//        ));
//
//        assertAll(
//                () -> assertEquals("SIMULACAO_INVALIDA", erro.getCodigo()),
//                () -> assertEquals("O prazo minimo e 1.", erro.getMessage())
//        );
//    }
}
