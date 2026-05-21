package caixa.exceptions;

public class SimulacaoInvalidaException extends BusinessException {

    public SimulacaoInvalidaException(String message) {
        super("SIMULACAO_INVALIDA", message);
    }
}
