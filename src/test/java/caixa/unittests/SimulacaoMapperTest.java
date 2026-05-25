package caixa.unittests;

import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.ResultadoCalculoDTO;
import caixa.dto.SimulacaoConsultaResponseDTO;
import caixa.dto.SimulacaoCriadaResponseDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.mapper.SimulacaoMapper;
import caixa.model.MemoriaCalculo;
import caixa.model.Simulacao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SimulacaoMapperTest {

    @Test
    void deveConverterEntradaEResultadoParaEntityComSucesso() {
        SimulacaoEntradaDTO entrada = new SimulacaoEntradaDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                2
        );
        ResultadoCalculoDTO resultado = new ResultadoCalculoDTO(
                new BigDecimal("1020.10"),
                new BigDecimal("20.10"),
                List.of(
                        new MemoriaCalculoDTO(1,
                                new BigDecimal("1000.00"),
                                new BigDecimal("10.00"),
                                new BigDecimal("1010.00")),
                        new MemoriaCalculoDTO(2,
                                new BigDecimal("1010.00"),
                                new BigDecimal("10.10"),
                                new BigDecimal("1020.10"))
                )
        );

        Simulacao entity = SimulacaoMapper.toEntity(entrada, resultado);

        assertAll(
                () -> assertNull(entity.getId()),
                () -> assertEquals(new BigDecimal("1000.00"), entity.getValorInicial()),
                () -> assertEquals(new BigDecimal("1.00"), entity.getTaxaJurosMensal()),
                () -> assertEquals(2, entity.getPrazoMeses()),
                () -> assertEquals(new BigDecimal("1020.10"), entity.getValorTotalFinal()),
                () -> assertEquals(new BigDecimal("20.10"), entity.getValorTotalJuros()),
                () -> assertEquals(2, entity.getMemoriaCalculo().size())
        );
    }

    @Test
    void deveConverterEntityParaRespostaDeCriacaoComSucesso() {
        Simulacao entity = criarSimulacao();

        SimulacaoCriadaResponseDTO dto = SimulacaoMapper.toCriadaResponseDTO(entity);

        assertAll(
                () -> assertEquals(1L, dto.id()),
                () -> assertEquals(new BigDecimal("1020.10"), dto.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("20.10"), dto.valorTotalJuros()),
                () -> assertEquals(2, dto.memoriaCalculo().size())
        );
    }

    @Test
    void deveConverterEntityParaRespostaDeConsultaComSucesso() {
        Simulacao entity = criarSimulacao();

        SimulacaoConsultaResponseDTO dto = SimulacaoMapper.toConsultaResponseDTO(entity);

        assertAll(
                () -> assertEquals(1L, dto.id()),
                () -> assertEquals(new BigDecimal("1000.00"), dto.valorInicial()),
                () -> assertEquals(new BigDecimal("1.00"), dto.taxaJuros()),
                () -> assertEquals(2, dto.prazo()),
                () -> assertEquals(new BigDecimal("1020.10"), dto.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("20.10"), dto.valorTotalJuros()),
                () -> assertEquals(2, dto.memoriaCalculo().size())
        );
    }

    private Simulacao criarSimulacao() {
        return new Simulacao(
                1L,
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                2,
                new BigDecimal("1020.10"),
                new BigDecimal("20.10"),
                List.of(
                        new MemoriaCalculo(1,
                                new BigDecimal("1000.00"),
                                new BigDecimal("10.00"),
                                new BigDecimal("1010.00")),
                        new MemoriaCalculo(2,
                                new BigDecimal("1010.00"),
                                new BigDecimal("10.10"),
                                new BigDecimal("1020.10"))
                )
        );
    }
}
