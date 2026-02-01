package com.cda.fintrack.dtos;

import java.time.LocalDate;
import java.util.List;

public record ReportResponseDTO(
    LocalDate startDate,
    LocalDate endDate,
    ReportSummaryDTO summary,
    List<SuspiciousTransactionDTO> suspiciousTransactions
) {
}
