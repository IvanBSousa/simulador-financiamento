package caixa.mapper;

import caixa.dto.SimulacaoRequestDTO;
import caixa.model.Simulacao;

public class SimulacaoRequestMapper {

    public static SimulacaoRequestDTO toDTO(Simulacao simulacao) {
        return new SimulacaoRequestDTO(
                simulacao.getValorTotalFinal(),
                simulacao.getValorTotalJuros(),
                simulacao.getMemoriaCalculo()
                        .stream()
                        .map(MemoriaCalculoMapper::toDTO)
                        .toList()
        );
    }

    public static Simulacao toEntity(SimulacaoRequestDTO dto) {

        Simulacao simulacao = new Simulacao();
        simulacao.setValorTotalFinal(dto.valorTotalFinal());
        simulacao.setValorTotalJuros(dto.valorTotalJuros());
        simulacao.setMemoriaCalculo(dto.memoriaCalculoDTO()
                .stream()
                .map(MemoriaCalculoMapper::toEntity)
                .toList());

        return simulacao;
    }
}
