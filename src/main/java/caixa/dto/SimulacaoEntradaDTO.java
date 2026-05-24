package caixa.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SimulacaoEntradaDTO(
        @NotNull
        BigDecimal valorInicial,
        BigDecimal taxaJurosMensal,
        Integer prazoMeses
) {
}
