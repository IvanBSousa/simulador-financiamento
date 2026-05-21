package caixa.service;

import caixa.dto.EntradaDTO;
import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.SimulacaoRequestDTO;
import caixa.dto.SimulacaoResponseDTO;
import caixa.exceptions.NotFoundException;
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

    public SimulacaoResponseDTO consultaPorId(Long id) {
        var simulacaoResponse = simulacaoRepository.findById(id);
        if (simulacaoResponse == null) {
            throw new NotFoundException("Simulação com ID " + id + " não encontrada!");
        }
        return SimulacaoResponseMapper.toDTO(simulacaoResponse);
    }

    @Transactional
    public void criaSimulacao(EntradaDTO entradaDTO) {

        List<MemoriaCalculoDTO> memoriaCalculo = calcularMemoria(
                entradaDTO.valorInicial(),
                entradaDTO.taxaJurosMensal(),
                entradaDTO.prazoMeses()
        );

        MemoriaCalculoDTO ultimoValor = memoriaCalculo.getLast();
        BigDecimal valorTotal = ultimoValor.saldoFinal();

        BigDecimal valorTotalJuros = memoriaCalculo.stream()
                .map(MemoriaCalculoDTO::juroMes)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        SimulacaoRequestDTO simulacaoDTO = new SimulacaoRequestDTO(
                entradaDTO.valorInicial(),
                entradaDTO.taxaJurosMensal(),
                entradaDTO.prazoMeses(),
                valorTotal,
                valorTotalJuros,
                memoriaCalculo
        );

        Simulacao simulacao = SimulacaoRequestMapper.toEntity(simulacaoDTO);

        simulacaoRepository.persist(simulacao);

    }

    private List<MemoriaCalculoDTO> calcularMemoria(BigDecimal valorInicial, BigDecimal taxaMensal, int prazo){
        List<MemoriaCalculoDTO> lista = new ArrayList<>();

        BigDecimal saldoAnterior = valorInicial;
        BigDecimal saldo = saldoAnterior;
        BigDecimal taxaDecimal = taxaMensal.movePointLeft(2);

        for (int mes = 1; mes <= prazo; mes++) {
            saldoAnterior = saldo;
            BigDecimal juros = saldo.multiply(taxaDecimal).setScale(2, RoundingMode.HALF_UP);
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
