package caixa.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record SimulacaoEntradaDTO(
        @NotNull(message = "O valor inicial deve ser informado.")
        @Positive(message = "O valor deve ser maior que zero.")
        @Digits(integer = 18, fraction = 2, message = "O valor inicial deve ter no máximo duas casas decimais.")
        BigDecimal valorInicial,

        @NotNull(message = "A taxa de juros mensal deve ser informada.")
        @Positive(message = "A taxa de juros mensal deve ser maior que zero.")
        @Digits(integer = 18, fraction = 2, message = "A taxa de juros mensal deve ter no máximo duas casas decimais.")
        BigDecimal taxaJurosMensal,

        @NotNull(message = "O prazo deve ser informado.")
        @Positive(message = "O prazo mínimo é 1.")
        Integer prazoMeses
) {
}
