package caixa.dto;

import java.math.BigDecimal;
import java.util.List;

public record SimulacaoCriadaResponseDTO(
        Long id,
        BigDecimal valorTotalFinal,
        BigDecimal valorTotalJuros,
        List<MemoriaCalculoDTO> memoriaCalculo
) {
}
