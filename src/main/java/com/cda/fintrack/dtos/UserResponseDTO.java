package com.cda.fintrack.dtos;

import java.time.LocalDateTime;

import com.cda.fintrack.entites.Role;

public record UserResponseDTO(
    Long id,
    String nom,
    String email,
    Role role,
    Boolean actif,
    LocalDateTime createdAt
) {
}
