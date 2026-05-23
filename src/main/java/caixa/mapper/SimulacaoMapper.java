package caixa.mapper;

import caixa.dto.ResultadoCalculoDTO;
import caixa.dto.SimulacaoConsultaResponseDTO;
import caixa.dto.SimulacaoCriadaResponseDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.model.Simulacao;

public class SimulacaoMapper {

    private SimulacaoMapper() {
    }

    public static Simulacao toEntity(SimulacaoEntradaDTO entrada, ResultadoCalculoDTO resultado) {
        Simulacao simulacao = new Simulacao();
        simulacao.setValorInicial(entrada.valorInicial());
        simulacao.setTaxaJurosMensal(entrada.taxaJurosMensal());
        simulacao.setPrazoMeses(entrada.prazoMeses());
        simulacao.setValorTotalFinal(resultado.valorTotalFinal());
        simulacao.setValorTotalJuros(resultado.valorTotalJuros());
        simulacao.setMemoriaCalculo(resultado.memoriaCalculo()
                .stream()
                .map(MemoriaCalculoMapper::toEntity)
                .toList());

        return simulacao;
    }

    public static SimulacaoCriadaResponseDTO toCriadaResponseDTO(Simulacao simulacao) {
        return new SimulacaoCriadaResponseDTO(
                simulacao.getId(),
                simulacao.getValorTotalFinal(),
                simulacao.getValorTotalJuros(),
                simulacao.getMemoriaCalculo()
                        .stream()
                        .map(MemoriaCalculoMapper::toDTO)
                        .toList()
        );
    }

    public static SimulacaoConsultaResponseDTO toConsultaResponseDTO(Simulacao simulacao) {
        return new SimulacaoConsultaResponseDTO(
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
}
