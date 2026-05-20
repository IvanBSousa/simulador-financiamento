package caixa.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Embeddable
public class MemoriaCalculo {

    private int mes;

    private BigDecimal saldoIncial;

    private BigDecimal juroMes;

    private BigDecimal saldoFinal;

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    public BigDecimal getSaldoIncial() {
        return saldoIncial;
    }

    public void setSaldoIncial(BigDecimal saldoIncial) {
        this.saldoIncial = saldoIncial;
    }

    public BigDecimal getJuroMes() {
        return juroMes;
    }

    public void setJuroMes(BigDecimal juroMes) {
        this.juroMes = juroMes;
    }

    public BigDecimal getSaldoFinal() {
        return saldoFinal;
    }

    public void setSaldoFinal(BigDecimal saldoFinal) {
        this.saldoFinal = saldoFinal;
    }

    public MemoriaCalculo(int mes, BigDecimal saldoIncial, BigDecimal juroMes, BigDecimal saldoFinal) {
        this.mes = mes;
        this.saldoIncial = saldoIncial;
        this.juroMes = juroMes;
        this.saldoFinal = saldoFinal;
    }

    public MemoriaCalculo() {
    }
}
