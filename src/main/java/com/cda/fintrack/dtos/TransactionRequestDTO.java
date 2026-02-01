package com.cda.fintrack.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.cda.fintrack.entites.TransactionCategory;
import com.cda.fintrack.entites.TransactionType;

import io.swagger.v3.oas.annotations.media.Schema;

public record TransactionRequestDTO(
    @Schema(description = "Montant de la transaction", example = "125.50")
    BigDecimal montant,
    @Schema(description = "Type de transaction", example = "DEBIT")
    TransactionType type,
    @Schema(description = "Date de l'opération", example = "2026-01-15")
    LocalDate dateOperation,
    @Schema(description = "Catégorie de transaction", example = "ACHAT")
    TransactionCategory categorie
) {
}
