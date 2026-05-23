package caixa.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResultadoCalculoDTO(
        BigDecimal valorTotalFinal,
        BigDecimal valorTotalJuros,
        List<MemoriaCalculoDTO> memoriaCalculo
) {
}
