package com.cda.fintrack.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cda.fintrack.dtos.ReportResponseDTO;
import com.cda.fintrack.dtos.ReportSummaryDTO;
import com.cda.fintrack.dtos.SuspiciousTransactionDTO;
import com.cda.fintrack.dtos.SuspiciousTransactionUserDTO;
import com.cda.fintrack.entites.AuditAction;
import com.cda.fintrack.entites.AuditEntityType;
import com.cda.fintrack.entites.Transaction;
import com.cda.fintrack.entites.TransactionType;
import com.cda.fintrack.entites.User;
import com.cda.fintrack.repositories.TransactionRepository;

@Service
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final AuditLogService auditLogService;

    @Value("${app.amount-alert}")
    private BigDecimal amountAlert;

    public ReportService(TransactionRepository transactionRepository,
                         AuditLogService auditLogService) {
        this.transactionRepository = transactionRepository;
        this.auditLogService = auditLogService;
    }

    public ReportResponseDTO generate(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "start and end are required");
        }
        if (start.isAfter(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "start must be before or equal to end");
        }
        PeriodWindow window = new PeriodWindow(start, end);
        List<Transaction> transactions = transactionRepository
                .findByDateOperationBetween(window.startDate, window.endDate);

        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalDebits = BigDecimal.ZERO;
        List<SuspiciousTransactionDTO> suspicious = new ArrayList<>();

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.CREDIT) {
                totalCredits = totalCredits.add(transaction.getMontant());
            } else if (transaction.getType() == TransactionType.DEBIT) {
                totalDebits = totalDebits.add(transaction.getMontant());
            }
            if (transaction.getMontant() != null && transaction.getMontant().compareTo(amountAlert) > 0) {
                suspicious.add(toSuspicious(transaction));
            }
        }

        ReportSummaryDTO summary = new ReportSummaryDTO(
                totalCredits,
                totalDebits,
                totalCredits.subtract(totalDebits),
                transactions.size());

        auditLogService.logCurrentUser(
                AuditAction.REPORT_GENERATED,
                AuditEntityType.REPORT,
                null,
                "Report generated from " + window.startDate + " to " + window.endDate);

        return new ReportResponseDTO(
                window.startDate,
                window.endDate,
                summary,
                suspicious
        );
    }

    private SuspiciousTransactionDTO toSuspicious(Transaction transaction) {
        User user = transaction.getCreatedBy();
        SuspiciousTransactionUserDTO createdBy = null;
        if (user != null) {
            createdBy = new SuspiciousTransactionUserDTO(user.getId(), user.getNom(), user.getRole());
        }
        String reason = "Amount exceeds the " + amountAlert + " limit";
        return new SuspiciousTransactionDTO(
                transaction.getId(),
                transaction.getMontant(),
                transaction.getType(),
                transaction.getCategorie(),
                transaction.getDateOperation(),
                createdBy,
                transaction.getStatut(),
                reason
        );
    }

    private static class PeriodWindow {
        private final LocalDate startDate;
        private final LocalDate endDate;

        private PeriodWindow(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }
    }
}
