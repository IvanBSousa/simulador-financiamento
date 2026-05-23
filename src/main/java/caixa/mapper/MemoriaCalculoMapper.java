package caixa.mapper;

import caixa.dto.MemoriaCalculoDTO;
import caixa.model.MemoriaCalculo;

public class MemoriaCalculoMapper {

    public static MemoriaCalculoDTO toDTO(MemoriaCalculo memoriaCalculo) {
        return new MemoriaCalculoDTO(
                memoriaCalculo.getMes(),
                memoriaCalculo.getSaldoInicial(),
                memoriaCalculo.getJuroMes(),
                memoriaCalculo.getSaldoFinal()
        );
    }

    public static MemoriaCalculo toEntity(MemoriaCalculoDTO dto) {

        MemoriaCalculo memoriaCalculo = new MemoriaCalculo();
        memoriaCalculo.setMes(dto.mes());
        memoriaCalculo.setSaldoInicial(dto.saldoInicial());
        memoriaCalculo.setJuroMes(dto.juroMes());
        memoriaCalculo.setSaldoFinal(dto.saldoFinal());

        return memoriaCalculo;
    }
}
