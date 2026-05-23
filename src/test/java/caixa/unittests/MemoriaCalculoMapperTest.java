package caixa.unittests;

import caixa.dto.MemoriaCalculoDTO;
import caixa.mapper.MemoriaCalculoMapper;
import caixa.model.MemoriaCalculo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MemoriaCalculoMapperTest {

    @Test
    void deveConverterEntityParaDTOComSucesso() {
        MemoriaCalculo entity = new MemoriaCalculo(
                1,
                new BigDecimal("1000.00"),
                new BigDecimal("10.00"),
                new BigDecimal("1010.00")
        );

        MemoriaCalculoDTO dto = MemoriaCalculoMapper.toDTO(entity);

        assertAll(
                () -> assertEquals(1, dto.mes()),
                () -> assertEquals(new BigDecimal("1000.00"), dto.saldoInicial()),
                () -> assertEquals(new BigDecimal("10.00"), dto.juroMes()),
                () -> assertEquals(new BigDecimal("1010.00"), dto.saldoFinal())
        );
    }

    @Test
    void deveConverterDTOParaEntityComSucesso() {
        MemoriaCalculoDTO dto = new MemoriaCalculoDTO(
                2,
                new BigDecimal("1010.00"),
                new BigDecimal("10.10"),
                new BigDecimal("1020.10")
        );

        MemoriaCalculo entity = MemoriaCalculoMapper.toEntity(dto);

        assertAll(
                () -> assertEquals(2, entity.getMes()),
                () -> assertEquals(new BigDecimal("1010.00"), entity.getSaldoInicial()),
                () -> assertEquals(new BigDecimal("10.10"), entity.getJuroMes()),
                () -> assertEquals(new BigDecimal("1020.10"), entity.getSaldoFinal())
        );
    }

    @Test
    void deveLancarErroAoConverterEntityNulaParaDTO() {
        assertThrows(NullPointerException.class, () -> MemoriaCalculoMapper.toDTO(null));
    }

    @Test
    void deveLancarErroAoConverterDTONuloParaEntity() {
        assertThrows(NullPointerException.class, () -> MemoriaCalculoMapper.toEntity(null));
    }
}
