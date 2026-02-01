package com.cda.fintrack.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.cda.fintrack.entites.TransactionCategory;
import com.cda.fintrack.entites.TransactionStatus;
import com.cda.fintrack.entites.TransactionType;

public record TransactionResponseDTO(
    Long id,
    BigDecimal montant,
    TransactionType type,
    LocalDate dateOperation,
    TransactionCategory categorie,
    TransactionStatus statut,
    Long createdById,
    LocalDateTime createdAt
) {
}
