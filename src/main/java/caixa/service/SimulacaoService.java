package caixa.service;

import caixa.dto.ResultadoSimulacaoDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.dto.SimulacaoRequestDTO;
import caixa.dto.SimulacaoResponseDTO;
import caixa.exceptions.NotFoundException;
import caixa.mapper.SimulacaoRequestMapper;
import caixa.mapper.SimulacaoResponseMapper;
import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class SimulacaoService {

    private final SimulacaoRepository simulacaoRepository;
    private final SimuladorFinanciamentoCalculator calculator;

    public SimulacaoService(SimulacaoRepository simulacaoRepository, SimuladorFinanciamentoCalculator calculator) {
        this.simulacaoRepository = simulacaoRepository;
        this.calculator = calculator;
    }

    public SimulacaoResponseDTO consultaPorId(Long id) {
        var simulacaoResponse = simulacaoRepository.findById(id);
        if (simulacaoResponse == null) {
            throw new NotFoundException("Simulação com ID " + id + " não encontrada!");
        }
        return SimulacaoResponseMapper.toDTO(simulacaoResponse);
    }

    @Transactional
    public void criaSimulacao(SimulacaoEntradaDTO entradaDTO) {

        ResultadoSimulacaoDTO resultado = calculator.calcular(
                entradaDTO.valorInicial(),
                entradaDTO.taxaJurosMensal(),
                entradaDTO.prazoMeses()
        );

        SimulacaoRequestDTO simulacaoDTO = new SimulacaoRequestDTO(
                entradaDTO.valorInicial(),
                entradaDTO.taxaJurosMensal(),
                entradaDTO.prazoMeses(),
                resultado.valorTotalFinal(),
                resultado.valorTotalJuros(),
                resultado.memoriaCalculo()
        );

        Simulacao simulacao = SimulacaoRequestMapper.toEntity(simulacaoDTO);

        simulacaoRepository.persist(simulacao);

    }
}
