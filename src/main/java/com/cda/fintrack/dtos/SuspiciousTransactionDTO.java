package com.cda.fintrack.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.cda.fintrack.entites.TransactionCategory;
import com.cda.fintrack.entites.TransactionStatus;
import com.cda.fintrack.entites.TransactionType;

public record SuspiciousTransactionDTO(
    Long id,
    BigDecimal amount,
    TransactionType type,
    TransactionCategory category,
    LocalDate date,
    SuspiciousTransactionUserDTO createdBy,
    TransactionStatus status,
    String reason
) {
}
