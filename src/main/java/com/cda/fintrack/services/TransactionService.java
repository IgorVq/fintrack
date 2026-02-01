package com.cda.fintrack.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cda.fintrack.dtos.TransactionRequestDTO;
import com.cda.fintrack.dtos.TransactionResponseDTO;
import com.cda.fintrack.entites.AuditAction;
import com.cda.fintrack.entites.AuditEntityType;
import com.cda.fintrack.entites.Transaction;
import com.cda.fintrack.entites.TransactionCategory;
import com.cda.fintrack.entites.TransactionStatus;
import com.cda.fintrack.entites.TransactionType;
import com.cda.fintrack.entites.User;
import com.cda.fintrack.entites.TransactionValidation;
import com.cda.fintrack.entites.Role;
import com.cda.fintrack.mappers.TransactionMapper;
import com.cda.fintrack.repositories.TransactionRepository;
import com.cda.fintrack.repositories.TransactionValidationRepository;
import com.cda.fintrack.repositories.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;
    private final TransactionValidationRepository validationRepository;
    private final AuditLogService auditLogService;

    public List<TransactionResponseDTO> findAll() {
        List<Transaction> transactions = transactionRepository.findAll();
        return transactionMapper.toDTO(transactions);
    }

    public List<TransactionResponseDTO> findFiltered(TransactionType type,
                                                     TransactionCategory category,
                                                     LocalDate start,
                                                     LocalDate end) {
        if ((start != null && end == null) || (start == null && end != null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "start and end must be provided together");
        }
        if (start != null && end != null && start.isAfter(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "start must be before or equal to end");
        }

        List<Transaction> transactions;
        if (start != null && end != null) {
            transactions = transactionRepository.findByDateOperationBetween(start, end);
        } else {
            transactions = transactionRepository.findAll();
        }

        List<Transaction> filtered = transactions.stream()
                .filter(t -> type == null || t.getType() == type)
                .filter(t -> category == null || t.getCategorie() == category)
                .collect(Collectors.toList());

        return transactionMapper.toDTO(filtered);
    }

    public TransactionResponseDTO find(Long id) {
        Objects.requireNonNull(id, "id");
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        return transactionMapper.toDTO(transaction);
    }

    public void update(Long id, TransactionRequestDTO request) {
        Objects.requireNonNull(id, "id");
        Transaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        if (existing.getStatut() != TransactionStatus.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "INVALID_STATE: Transaction must be EN_ATTENTE");
        }
        User currentUser = getCurrentUser();
        if (existing.getCreatedBy() == null || !existing.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Transaction does not belong to current user");
        }
        Transaction transactionToUpdate = transactionMapper.toEntity(request);
        transactionToUpdate.setId(id);
        transactionToUpdate.setStatut(TransactionStatus.EN_ATTENTE);
        transactionToUpdate.setCreatedBy(existing.getCreatedBy());
        Transaction saved = transactionRepository.save(transactionToUpdate);
        auditLogService.logCurrentUser(
                AuditAction.TRANSACTION_UPDATED,
                AuditEntityType.TRANSACTION,
                saved.getId(),
                "Transaction updated");
    }

    public TransactionResponseDTO save(TransactionRequestDTO request) {
        Transaction transactionToSave = transactionMapper.toEntity(request);
        transactionToSave.setStatut(TransactionStatus.EN_ATTENTE);
        transactionToSave.setCreatedBy(getCurrentUser());
        Transaction saved = transactionRepository.save(transactionToSave);
        auditLogService.logCurrentUser(
                AuditAction.TRANSACTION_CREATED,
                AuditEntityType.TRANSACTION,
                saved.getId(),
                "Transaction created");
        return transactionMapper.toDTO(saved);
    }

    public void remove(Long id) {
        Objects.requireNonNull(id, "id");
        if (!transactionRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found");
        }
        transactionRepository.deleteById(id);
    }

    public void validate(Long id) {
        Objects.requireNonNull(id, "id");
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        if (transaction.getStatut() != TransactionStatus.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "INVALID_STATE: Transaction must be EN_ATTENTE");
        }
        User validator = getCurrentUser();
        transaction.setStatut(TransactionStatus.VALIDEE);
        transactionRepository.save(transaction);
        saveValidation(transaction, validator, TransactionStatus.EN_ATTENTE, TransactionStatus.VALIDEE, Role.MANAGER);
        auditLogService.logWithUser(
                validator,
                AuditAction.TRANSACTION_VALIDATED,
                AuditEntityType.TRANSACTION,
                transaction.getId(),
                "Transaction validated by manager");
    }

    public void finalizeTransaction(Long id) {
        Objects.requireNonNull(id, "id");
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        if (transaction.getStatut() != TransactionStatus.VALIDEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "INVALID_STATE: Transaction must be VALIDEE");
        }
        User validator = getCurrentUser();
        transaction.setStatut(TransactionStatus.FINALISEE);
        transactionRepository.save(transaction);
        saveValidation(transaction, validator, TransactionStatus.VALIDEE, TransactionStatus.FINALISEE, Role.ADMIN);
        auditLogService.logWithUser(
                validator,
                AuditAction.TRANSACTION_FINALIZED,
                AuditEntityType.TRANSACTION,
                transaction.getId(),
                "Transaction finalized by admin");
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private void saveValidation(Transaction transaction,
                                User validator,
                                TransactionStatus before,
                                TransactionStatus after,
                                Role role) {
        TransactionValidation validation = new TransactionValidation();
        validation.setTransaction(transaction);
        validation.setValidator(validator);
        validation.setRole(role);
        validation.setStatusBefore(before);
        validation.setStatusAfter(after);
        validationRepository.save(validation);
    }
}
