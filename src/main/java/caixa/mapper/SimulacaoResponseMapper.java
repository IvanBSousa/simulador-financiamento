package caixa.mapper;

import caixa.dto.SimulacaoResponseDTO;
import caixa.model.Simulacao;

public class SimulacaoResponseMapper {

    public static SimulacaoResponseDTO toDTO(Simulacao simulacao) {
        return new SimulacaoResponseDTO(
                simulacao.getId(),
                simulacao.getValorInicial(),
                simulacao.getTaxaJurosMensal(),
                simulacao.getPrazoMeses(),
                simulacao.getValorTotalFinal(),
                simulacao.getValorTotalJuros(),
                simulacao.getMemoriaCalculo()
                        .stream()
                        .map(MemoriaCalculoMapper::toDTO)
                        .toList()
        );
    }

    public static Simulacao toEntity(SimulacaoResponseDTO dto) {

        Simulacao simulacao = new Simulacao();
        simulacao.setId(dto.id());
        simulacao.setValorInicial(dto.valorInicial());
        simulacao.setTaxaJurosMensal(dto.taxaJuros());
        simulacao.setPrazoMeses(dto.prazo());
        simulacao.setValorTotalFinal(dto.valorTotalFinal());
        simulacao.setValorTotalJuros(dto.valorTotalJuros());
        simulacao.setMemoriaCalculo(dto.memoriaCalculoDTO()
                .stream()
                .map(MemoriaCalculoMapper::toEntity)
                .toList());

        return simulacao;
    }
}
