package com.cda.fintrack.dtos;

import com.cda.fintrack.entites.Role;

public record SuspiciousTransactionUserDTO(
    Long id,
    String name,
    Role role
) {
}
