package caixa.service;

import caixa.dto.ResultadoCalculoDTO;
import caixa.dto.SimulacaoConsultaResponseDTO;
import caixa.dto.SimulacaoCriadaResponseDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.exceptions.NotFoundException;
import caixa.mapper.SimulacaoMapper;
import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import caixa.validation.ValidarEntrada;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class SimulacaoService {

    private final SimulacaoRepository simulacaoRepository;
    private final SimuladorFinanciamentoCalculator calculator;
    private final ValidarEntrada validacao;

    public SimulacaoService(SimulacaoRepository simulacaoRepository, SimuladorFinanciamentoCalculator calculator, ValidarEntrada validacao) {
        this.simulacaoRepository = simulacaoRepository;
        this.calculator = calculator;
        this.validacao = validacao;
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

        validacao.validarEntrada(entradaDTO);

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
