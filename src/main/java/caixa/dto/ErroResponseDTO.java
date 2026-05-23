package caixa.dto;

public record ErroResponseDTO(
        String codigo,
        String detalhes,
        String path
) {
}
