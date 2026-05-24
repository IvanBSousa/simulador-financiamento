package caixa.service;

import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.ResultadoCalculoDTO;
import caixa.exceptions.SimulacaoInvalidaException;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class SimuladorFinanciamentoCalculator {

    public ResultadoCalculoDTO calcular(BigDecimal valorInicial, BigDecimal valorJurosMensal, int prazoMeses) {
//        Objects.requireNonNull(valorInicial, "O valor inicial nao pode ser nulo.");
//        Objects.requireNonNull(valorJurosMensal, "A taxa mensal nao pode ser nula.");

        if (prazoMeses <= 0) {
            throw new SimulacaoInvalidaException("O prazo minimo e 1.");
        }

        List<MemoriaCalculoDTO> memoriaCalculo = calcularMemoria(valorInicial, valorJurosMensal, prazoMeses);
        BigDecimal valorTotalFinal = memoriaCalculo.getLast().saldoFinal();
        BigDecimal valorTotalJuros = memoriaCalculo.stream()
                .map(MemoriaCalculoDTO::juroMes)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new ResultadoCalculoDTO(valorTotalFinal, valorTotalJuros, memoriaCalculo);
    }

    private List<MemoriaCalculoDTO> calcularMemoria(BigDecimal valorInicial, BigDecimal taxaMensal, int prazoMeses) {
        List<MemoriaCalculoDTO> memoriaCalculo = new ArrayList<>();
        BigDecimal saldo = valorInicial;
        BigDecimal taxaDecimal = taxaMensal.movePointLeft(2);

        for (int mes = 1; mes <= prazoMeses; mes++) {
            BigDecimal saldoInicial = saldo;
            BigDecimal juros = saldo.multiply(taxaDecimal);
            BigDecimal saldoFinal = saldo.add(juros);
            saldo = saldoFinal;

            memoriaCalculo.add(new MemoriaCalculoDTO(
                    mes,
                    monetario(saldoInicial),
                    monetario(juros),
                    monetario(saldoFinal)
            ));
        }

        return memoriaCalculo;
    }

    private BigDecimal monetario(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
