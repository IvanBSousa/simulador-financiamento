package caixa.dto;

public record ErroResponseDTO(
        int status,
        String erro,
        String detalhes,
        String path
) {
}
