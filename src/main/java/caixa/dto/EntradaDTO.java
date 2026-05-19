package caixa.dto;

import java.math.BigDecimal;

public record EntradaDTO(
        BigDecimal valorInicial,
        BigDecimal taxaJurosMensal,
        int prazoMeses
) {
}
