package caixa.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResultadoSimulacaoDTO(
        BigDecimal valorTotalFinal,
        BigDecimal valorTotalJuros,
        List<MemoriaCalculoDTO> memoriaCalculo
) {
}
