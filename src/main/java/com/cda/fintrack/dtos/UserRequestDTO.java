package com.cda.fintrack.dtos;

import com.cda.fintrack.entites.Role;

public record UserRequestDTO(
    String nom,
    String email,
    String password,
    Role role,
    Boolean actif
) {
}
