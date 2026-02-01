package com.cda.fintrack.dtos;

public record ErrorResponseDTO(
    String error,
    String message
) {
}
