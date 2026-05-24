package caixa.exceptions;

public class BusinessException extends RuntimeException {

    private final String erro;

    public BusinessException(String erro, String message) {
        super(message);
        this.erro = erro;
    }

    public String getCodigo() {
        return erro;
    }
}

