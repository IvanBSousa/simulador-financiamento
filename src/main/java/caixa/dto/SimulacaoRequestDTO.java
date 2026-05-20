package caixa.dto;

import java.math.BigDecimal;
import java.util.List;

public record SimulacaoRequestDTO(
        BigDecimal valorTotalFinal,
        BigDecimal valorTotalJuros,
        List<MemoriaCalculoDTO> memoriaCalculoDTO
) {
}