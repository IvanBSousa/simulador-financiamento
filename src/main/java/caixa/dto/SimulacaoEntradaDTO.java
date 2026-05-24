package caixa.dto;

import java.math.BigDecimal;

public record SimulacaoEntradaDTO(
        BigDecimal valorInicial,
        BigDecimal taxaJurosMensal,
        Integer prazoMeses
) {
}
