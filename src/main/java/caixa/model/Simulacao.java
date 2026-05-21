package caixa.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

@Entity
public class Simulacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "valor_inicial", nullable = false)
    @Positive()
    private BigDecimal valorInicial;

    @Column(name = "taxa_juros_mensal", nullable = false)
    @Positive()
    private BigDecimal taxaJurosMensal;

    @Column(name = "prazo_meses", nullable = false)
    @Positive()
    private int prazoMeses;

    @Column(name = "valor_total_final")
    private BigDecimal valorTotalFinal;

    @Column(name = "valor_total_juros")
    private BigDecimal valorTotalJuros;

    @ElementCollection
    @CollectionTable(
            name = "memoria_calculo",
            joinColumns = @JoinColumn(name = "simulacao_id")
    )
    private List<MemoriaCalculo> memoriaCalculo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getValorTotalFinal() {
        return valorTotalFinal;
    }

    public void setValorTotalFinal(BigDecimal valorTotalFinal) {
        this.valorTotalFinal = valorTotalFinal;
    }

    public BigDecimal getValorTotalJuros() {
        return valorTotalJuros;
    }

    public void setValorTotalJuros(BigDecimal valorTotalJuros) {
        this.valorTotalJuros = valorTotalJuros;
    }

    public List<MemoriaCalculo> getMemoriaCalculo() {
        return memoriaCalculo;
    }

    public void setMemoriaCalculo(List<MemoriaCalculo> memoriaCalculo) {
        this.memoriaCalculo = memoriaCalculo;
    }

    public BigDecimal getValorInicial() {
        return valorInicial;
    }

    public void setValorInicial(BigDecimal valorInicial) {
        this.valorInicial = valorInicial;
    }

    public BigDecimal getTaxaJurosMensal() {
        return taxaJurosMensal;
    }

    public void setTaxaJurosMensal(BigDecimal taxaJurosMensal) {
        this.taxaJurosMensal = taxaJurosMensal;
    }

    public int getPrazoMeses() {
        return prazoMeses;
    }

    public void setPrazoMeses(int prazoMeses) {
        this.prazoMeses = prazoMeses;
    }

    public Simulacao(Long id, BigDecimal valorInicial, BigDecimal taxaJurosMensal, int prazoMeses,
                     BigDecimal valorTotalFinal, BigDecimal valorTotalJuros, List<MemoriaCalculo> memoriaCalculo) {
        this.id = id;
        this.valorInicial = valorInicial;
        this.taxaJurosMensal = taxaJurosMensal;
        this.prazoMeses = prazoMeses;
        this.valorTotalFinal = valorTotalFinal;
        this.valorTotalJuros = valorTotalJuros;
        this.memoriaCalculo = memoriaCalculo;
    }

    public Simulacao() {
    }
}
