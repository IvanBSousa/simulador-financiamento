package caixa.mapper;

import caixa.dto.SimulacaoDTO;
import caixa.model.Simulacao;

public class SimulacaoMapper {

    public static SimulacaoDTO toDTO(Simulacao simulacao) {
        return new SimulacaoDTO(
                simulacao.getId(),
                simulacao.getValorTotalFinal(),
                simulacao.getValorTotalJuros(),
                simulacao.getMemoriaCalculo()
                        .stream()
                        .map(MemoriaCalculoMapper::toDTO)
                        .toList()
        );
    }

    public static Simulacao toEntity(SimulacaoDTO dto) {

        Simulacao simulacao = new Simulacao();
        simulacao.setId(dto.id());
        simulacao.setValorTotalFinal(dto.valorTotalFinal());
        simulacao.setValorTotalJuros(dto.valorTotalJuros());
        simulacao.setMemoriaCalculo(dto.memoriaCalculoDTO()
                .stream()
                .map(MemoriaCalculoMapper::toEntity)
                .toList());

        return simulacao;
    }
}
