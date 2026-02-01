package com.cda.fintrack.dtos;

public record AuthRequestDTO(
    String email,
    String password
) {
}
