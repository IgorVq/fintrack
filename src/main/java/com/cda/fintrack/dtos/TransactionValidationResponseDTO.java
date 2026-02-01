package com.cda.fintrack.dtos;

import java.time.LocalDateTime;

import com.cda.fintrack.entites.Role;
import com.cda.fintrack.entites.TransactionStatus;

public record TransactionValidationResponseDTO(
    Long id,
    Long transactionId,
    Long validatorId,
    Role role,
    TransactionStatus statusBefore,
    TransactionStatus statusAfter,
    LocalDateTime validatedAt
) {
}
