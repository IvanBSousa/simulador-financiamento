package caixa.service;

import caixa.dto.EntradaDTO;
import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.SimulacaoRequestDTO;
import caixa.mapper.SimulacaoRequestMapper;
import caixa.mapper.SimulacaoResponseMapper;
import caixa.model.Simulacao;
import caixa.repository.SimulacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class SimulacaoService {

    private final SimulacaoRepository simulacaoRepository;

    public SimulacaoService(SimulacaoRepository simulacaoRepository) {
        this.simulacaoRepository = simulacaoRepository;
    }

    @Transactional
    public void salvaSimulacao(SimulacaoRequestDTO simulacaoRequestDTO) {

        Simulacao simulacao = SimulacaoRequestMapper.toEntity(simulacaoRequestDTO);

        simulacaoRepository.persist(simulacao);

    }

    public void criaSimulacao(EntradaDTO entradaDTO) {

        SimulacaoRequestDTO simulacaoDTO = new SimulacaoRequestDTO(
                calculaValorFinal(entradaDTO.valorInicial(),entradaDTO.taxaJurosMensal(), entradaDTO.prazoMeses()),
                calculaTotalJuros(entradaDTO.valorInicial(),entradaDTO.taxaJurosMensal(), entradaDTO.prazoMeses()),
                calcularMemoria(entradaDTO.valorInicial(),entradaDTO.taxaJurosMensal(), entradaDTO.prazoMeses())
        );

        Simulacao simulacao = SimulacaoRequestMapper.toEntity(simulacaoDTO);

        simulacaoRepository.persist(simulacao);

    }

    private BigDecimal calculaTotalJuros(BigDecimal valor, BigDecimal taxaMensal, int meses) {
        BigDecimal valorFinal = new BigDecimal(String.valueOf(calculaValorFinal(valor, taxaMensal, meses)));
        return valorFinal.subtract(valor);
    }

    private BigDecimal calculaValorFinal(BigDecimal valor, BigDecimal taxaMensal, int meses) {
        double vf = valor.doubleValue() * Math.pow(1 + taxaMensal.doubleValue(), meses);
        return BigDecimal.valueOf(vf).setScale(2, RoundingMode.HALF_UP);
    }

    private List<MemoriaCalculoDTO> calcularMemoria(BigDecimal valorInicial, BigDecimal taxaMensal, int prazo){
        List<MemoriaCalculoDTO> lista = new ArrayList<>();

        BigDecimal saldoAnterior = valorInicial;
        BigDecimal saldo = saldoAnterior;

        for (int mes = 1; mes <= prazo; mes++) {
            saldoAnterior = saldo;
            BigDecimal juros = saldo.multiply(taxaMensal).setScale(2, RoundingMode.HALF_UP);
            BigDecimal saldoFinalMes = saldo.add(juros).setScale(2, RoundingMode.HALF_UP);
            saldo = saldoFinalMes;

            lista.add(new MemoriaCalculoDTO(
                    mes,
                    saldoAnterior,
                    juros,
                    saldoFinalMes
            ));
        }

        return lista;
    }
}
