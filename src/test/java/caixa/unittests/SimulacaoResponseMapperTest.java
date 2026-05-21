package caixa.unittests;

import caixa.dto.MemoriaCalculoDTO;
import caixa.dto.SimulacaoResponseDTO;
import caixa.mapper.SimulacaoResponseMapper;
import caixa.model.MemoriaCalculo;
import caixa.model.Simulacao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulacaoResponseMapperTest {

    @Test
    void deveConverterEntityParaDTOComSucesso() {
        Simulacao entity = new Simulacao(
                5L,
                new BigDecimal("1200.00"),
                new BigDecimal("2.00"),
                1,
                new BigDecimal("1224.00"),
                new BigDecimal("24.00"),
                List.of(new MemoriaCalculo(
                        1,
                        new BigDecimal("1200.00"),
                        new BigDecimal("24.00"),
                        new BigDecimal("1224.00")
                ))
        );

        SimulacaoResponseDTO dto = SimulacaoResponseMapper.toDTO(entity);

        assertAll(
                () -> assertEquals(5L, dto.id()),
                () -> assertEquals(new BigDecimal("1200.00"), dto.valorInicial()),
                () -> assertEquals(new BigDecimal("2.00"), dto.taxaJuros()),
                () -> assertEquals(1, dto.prazo()),
                () -> assertEquals(new BigDecimal("1224.00"), dto.valorTotalFinal()),
                () -> assertEquals(new BigDecimal("24.00"), dto.valorTotalJuros()),
                () -> assertEquals(1, dto.memoriaCalculoDTO().size())
        );
    }

    @Test
    void deveConverterDTOParaEntityComSucesso() {
        SimulacaoResponseDTO dto = new SimulacaoResponseDTO(
                7L,
                new BigDecimal("900.00"),
                new BigDecimal("1.00"),
                1,
                new BigDecimal("909.00"),
                new BigDecimal("9.00"),
                List.of(new MemoriaCalculoDTO(
                        1,
                        new BigDecimal("900.00"),
                        new BigDecimal("9.00"),
                        new BigDecimal("909.00")
                ))
        );

        Simulacao entity = SimulacaoResponseMapper.toEntity(dto);

        assertAll(
                () -> assertEquals(7L, entity.getId()),
                () -> assertEquals(new BigDecimal("900.00"), entity.getValorInicial()),
                () -> assertEquals(new BigDecimal("1.00"), entity.getTaxaJurosMensal()),
                () -> assertEquals(1, entity.getPrazoMeses()),
                () -> assertEquals(new BigDecimal("909.00"), entity.getValorTotalFinal()),
                () -> assertEquals(new BigDecimal("9.00"), entity.getValorTotalJuros()),
                () -> assertEquals(1, entity.getMemoriaCalculo().size())
        );
    }

    @Test
    void deveLancarErroAoConverterEntityComMemoriaNula() {
        Simulacao entity = new Simulacao();
        entity.setMemoriaCalculo(null);

        assertThrows(NullPointerException.class, () -> SimulacaoResponseMapper.toDTO(entity));
    }
}
