package caixa.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

@Entity
public class Simulacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "valor_inicial", nullable = false, precision = 19, scale = 2)
//    @NotNull(message = "O valor inicial deve ser informado.")
//    @Positive(message = "O valor deve ser maior que zero.")
//    @Digits(integer = 18, fraction = 2, message = "O valor inicial deve ter no máximo duas casas decimais.")
    private BigDecimal valorInicial;

    @Column(name = "taxa_juros_mensal", nullable = false, precision = 19, scale = 2)
//    @NotNull(message = "A taxa de juros mensal deve ser informada.")
//    @Positive(message = "A taxa de juros mensal deve ser maior que zero.")
//    @Digits(integer = 18, fraction = 2, message = "A taxa de juros mensal deve ter no máximo duas casas decimais.")
    private BigDecimal taxaJurosMensal;

    @Column(name = "prazo_meses", nullable = false)
//    @NotNull(message = "O prazo deve ser informado.")
//    @Positive(message = "O prazo mínimo é 1.")
    private int prazoMeses;

    @Column(name = "valor_total_final", nullable = false, precision = 19, scale = 2)
    private BigDecimal valorTotalFinal;

    @Column(name = "valor_total_juros", nullable = false, precision = 19, scale = 2)
    private BigDecimal valorTotalJuros;

    @ElementCollection
    @CollectionTable(
            name = "memoria_calculo",
            joinColumns = @JoinColumn(name = "simulacao_id")
    )
    @OrderColumn(name = "ordem")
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
