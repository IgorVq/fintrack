package com.cda.fintrack.dtos;

import java.math.BigDecimal;

public record ReportSummaryDTO(
    BigDecimal totalCredits,
    BigDecimal totalDebits,
    BigDecimal balance,
    long transactionsCount
) {
}
