package caixa.dto;

import java.math.BigDecimal;

public record MemoriaCalculoDTO(
        int mes,
        BigDecimal saldoInicial,
        BigDecimal juroMes,
        BigDecimal saldoFinal
) {
}
