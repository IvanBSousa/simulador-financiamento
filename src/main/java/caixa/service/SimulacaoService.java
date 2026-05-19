package caixa.service;

import caixa.dto.EntradaDTO;
import caixa.dto.SimulacaoDTO;
import caixa.repository.SimulacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
public class SimulacaoService {

    private final SimulacaoRepository simulacaoRepository;

    public SimulacaoService(SimulacaoRepository simulacaoRepository) {
        this.simulacaoRepository = simulacaoRepository;
    }

    @Transactional
    public void salvaSimulacao(EntradaDTO entradaDTO) {


        simulacaoRepository.persist();
    }

    private SimulacaoDTO criaSimulacao(EntradaDTO entradaDTO) {


    }

    private BigDecimal calculaJuros(BigDecimal valor, BigDecimal taxaMensal, int meses) {
        double vf = valor.doubleValue() * Math.pow(1 + taxaMensal.doubleValue(), meses);
        return BigDecimal.valueOf(vf).setScale(2, RoundingMode.HALF_UP);
    }
}
