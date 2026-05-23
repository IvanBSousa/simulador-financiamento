package caixa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class MemoriaCalculo {

    private int mes;

    @Column(name = "saldo_inicial", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "juro_mes", nullable = false, precision = 19, scale = 2)
    private BigDecimal juroMes;

    @Column(name = "saldo_final", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoFinal;

    public int getMes() {
        return mes;
    }

    public void setMes(int mes) {
        this.mes = mes;
    }

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public void setSaldoInicial(BigDecimal saldoInicial) {
        this.saldoInicial = saldoInicial;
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

    public MemoriaCalculo(int mes, BigDecimal saldoInicial, BigDecimal juroMes, BigDecimal saldoFinal) {
        this.mes = mes;
        this.saldoInicial = saldoInicial;
        this.juroMes = juroMes;
        this.saldoFinal = saldoFinal;
    }

    public MemoriaCalculo() {
    }
}
