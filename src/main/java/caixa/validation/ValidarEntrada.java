package caixa.validation;

import caixa.dto.SimulacaoEntradaDTO;
import caixa.exceptions.SimulacaoInvalidaException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Payload;

import java.math.BigDecimal;

@ApplicationScoped
public class ValidarEntrada {

    public void validarEntrada(SimulacaoEntradaDTO entrada) {
        if (entrada.valorInicial() == null) {
            throw new SimulacaoInvalidaException("O valor inicial deve ser informado.");
        }
        if (entrada.taxaJurosMensal() == null) {
            throw new SimulacaoInvalidaException("A taxa de juros mensal deve ser informada.");
        }
        if (entrada.prazoMeses() == null) {
            throw new SimulacaoInvalidaException("O prazo deve ser informado.");
        }

        if (entrada.valorInicial().compareTo(BigDecimal.ZERO) <= 0) {
            throw new SimulacaoInvalidaException("O valor deve ser maior que zero.");
        }
        if (entrada.taxaJurosMensal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new SimulacaoInvalidaException("A taxa de juros mensal deve ser maior que zero.");
        }
        if (entrada.prazoMeses() <= 0) {
            throw new SimulacaoInvalidaException("O prazo mínimo é 1.");
        }

        if (entrada.valorInicial().scale() > 2) {
            throw new SimulacaoInvalidaException("O valor inicial deve ter no máximo duas casas decimais.");
        }
        if (entrada.taxaJurosMensal().scale() > 2) {
            throw new SimulacaoInvalidaException("A taxa de juros mensal deve ter no máximo duas casas decimais.");
        }
    }
}
