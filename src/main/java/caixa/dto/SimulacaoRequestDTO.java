package caixa.dto;

import java.math.BigDecimal;
import java.util.List;

public record SimulacaoRequestDTO(
        BigDecimal valorInicial,
        BigDecimal taxaJuros,
        int prazo,
        BigDecimal valorTotalFinal,
        BigDecimal valorTotalJuros,
        List<MemoriaCalculoDTO> memoriaCalculoDTO
) {
}