package caixa.service;

import caixa.dto.ResultadoCalculoDTO;
import caixa.dto.SimulacaoConsultaResponseDTO;
import caixa.dto.SimulacaoCriadaResponseDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.exceptions.NotFoundException;
import caixa.mapper.SimulacaoMapper;
import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.Objects;

@ApplicationScoped
public class SimulacaoService {

    private final SimulacaoRepository simulacaoRepository;
    private final SimuladorFinanciamentoCalculator calculator;

    public SimulacaoService(SimulacaoRepository simulacaoRepository, SimuladorFinanciamentoCalculator calculator) {
        this.simulacaoRepository = simulacaoRepository;
        this.calculator = calculator;
    }

    public SimulacaoConsultaResponseDTO consultaPorId(Long id) {
        Simulacao simulacao = simulacaoRepository.findById(id);
        if (simulacao == null) {
            throw new NotFoundException("Simulacao com ID " + id + " nao encontrada!");
        }
        return SimulacaoMapper.toConsultaResponseDTO(simulacao);
    }

    @Transactional
    public SimulacaoCriadaResponseDTO criaSimulacao(SimulacaoEntradaDTO entradaDTO) {
        Objects.requireNonNull(entradaDTO, "A entrada da simulacao nao pode ser nula.");

        ResultadoCalculoDTO resultado = calculator.calcular(
                entradaDTO.valorInicial(),
                entradaDTO.taxaJurosMensal(),
                entradaDTO.prazoMeses()
        );

        Simulacao simulacao = SimulacaoMapper.toEntity(entradaDTO, resultado);

        simulacaoRepository.persistAndFlush(simulacao);

        return SimulacaoMapper.toCriadaResponseDTO(simulacao);
    }
}
