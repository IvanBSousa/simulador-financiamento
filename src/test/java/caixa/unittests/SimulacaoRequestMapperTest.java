package caixa.unittests;

import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.SimulacaoRequestDTO;
import caixa.mapper.SimulacaoRequestMapper;
import caixa.model.MemoriaCalculo;
import caixa.model.Simulacao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulacaoRequestMapperTest {

    @Test
    void deveConverterDTOParaEntityComSucesso() {
        SimulacaoRequestDTO dto = new SimulacaoRequestDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                2,
                new BigDecimal("1020.10"),
                new BigDecimal("20.10"),
                List.of(
                        new MemoriaCalculoDTO(1, new BigDecimal("1000.00"), new BigDecimal("10.00"), new BigDecimal("1010.00")),
                        new MemoriaCalculoDTO(2, new BigDecimal("1010.00"), new BigDecimal("10.10"), new BigDecimal("1020.10"))
                )
        );

        Simulacao entity = SimulacaoRequestMapper.toEntity(dto);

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
    void deveConverterEntityParaDTOComSucesso() {
        Simulacao entity = new Simulacao(
                1L,
                new BigDecimal("800.00"),
                new BigDecimal("1.50"),
                1,
                new BigDecimal("812.00"),
                new BigDecimal("12.00"),
                List.of(new MemoriaCalculo(
                        1,
                        new BigDecimal("800.00"),
                        new BigDecimal("12.00"),
                        new BigDecimal("812.00")
                ))
        );

        SimulacaoRequestDTO dto = SimulacaoRequestMapper.toDTO(entity);

        assertAll(
                () -> assertEquals(new BigDecimal("800.00"), dto.valorInicial()),
                () -> assertEquals(new BigDecimal("1.50"), dto.taxaJuros()),
                () -> assertEquals(1, dto.prazo()),
                () -> assertEquals(new BigDecimal("812.00"), dto.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("12.00"), dto.valorTotalJuros()),
                () -> assertEquals(1, dto.memoriaCalculoDTO().size())
        );
    }

    @Test
    void deveLancarErroAoConverterDTOComMemoriaNula() {
        SimulacaoRequestDTO dto = new SimulacaoRequestDTO(
                new BigDecimal("1000.00"),
                new BigDecimal("1.00"),
                1,
                new BigDecimal("1010.00"),
                new BigDecimal("10.00"),
                null
        );

        assertThrows(NullPointerException.class, () -> SimulacaoRequestMapper.toEntity(dto));
    }
}
