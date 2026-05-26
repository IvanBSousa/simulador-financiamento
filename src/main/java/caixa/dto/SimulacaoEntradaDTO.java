package caixa.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "SimulacaoRequest", description = "Payload para criar uma simulacao de financiamento")
public record SimulacaoEntradaDTO(
        @Positive(message = "O valor inicial deve ser positivo.")
        @NotNull(message = "O valor inicial deve ser informado.")
        @Digits(integer = 19, fraction = 2, message = "O valor inicial deve ter até duas casas decimais.")
        @Schema(examples = {"1000", "1000.5", "1000.55"})
        BigDecimal valorInicial,

        @Positive(message = "A taxa de juros deve ser positiva.")
        @NotNull(message = "A taxa de juros deve ser informada.")
        @Digits(integer = 19, fraction = 2, message = "A taxa de juros deve ter até duas casas decimais.")
        @Schema(examples = {"1", "1.1", "1.15"})
        BigDecimal taxaJurosMensal,

        @Positive(message = "O prazo mínimo é 1.")
        @NotNull(message = "O prazo deve ser informado")
        @Schema(examples = {"12"})
        Integer prazoMeses
) {
}
