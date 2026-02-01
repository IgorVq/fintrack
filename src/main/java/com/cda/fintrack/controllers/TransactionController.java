package com.cda.fintrack.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.cda.fintrack.dtos.TransactionRequestDTO;
import com.cda.fintrack.dtos.TransactionResponseDTO;
import com.cda.fintrack.entites.TransactionCategory;
import com.cda.fintrack.entites.TransactionType;
import com.cda.fintrack.services.TransactionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;

@Controller
@RestController
@RequestMapping(value = "/api/transactions", produces = "application/json")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Liste des transactions", description = "Roles: COMPTABLE, MANAGER, ADMIN")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactions(
            @RequestParam(value = "type", required = false) TransactionType type,
            @RequestParam(value = "category", required = false) TransactionCategory category,
            @RequestParam(value = "start", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate start,
            @RequestParam(value = "end", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate end) {
        return ResponseEntity.ok(transactionService.findFiltered(type, category, start, end));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail transaction", description = "Roles: COMPTABLE, MANAGER, ADMIN")
    public ResponseEntity<TransactionResponseDTO> getTransaction(@PathVariable("id") Long id) {
        return ResponseEntity.ok(transactionService.find(id));
    }

    @PostMapping
    @Operation(summary = "Créer une transaction", description = "Roles: COMPTABLE")
    public ResponseEntity<TransactionResponseDTO> addTransaction(@RequestBody TransactionRequestDTO transaction) {
        TransactionResponseDTO created = transactionService.save(transaction);
        return ResponseEntity.status(HttpStatus.CREATED)
                .location(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(created.id())
                        .toUri())
                .body(created);
    }

    @PostMapping("/{id}/validate")
    @Operation(summary = "Valider une transaction", description = "Roles: MANAGER (statut EN_ATTENTE)")
    public ResponseEntity<String> validateTransaction(@PathVariable("id") Long id) {
        transactionService.validate(id);
        return ResponseEntity.ok("{\"message\": \"Transaction a bien ete validee\"}");
    }

    @PostMapping("/{id}/finalize")
    @Operation(summary = "Finaliser une transaction", description = "Roles: ADMIN (statut VALIDEE)")
    public ResponseEntity<String> finalizeTransaction(@PathVariable("id") Long id) {
        transactionService.finalizeTransaction(id);
        return ResponseEntity.ok("{\"message\": \"Transaction a bien ete finalisee\"}");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une transaction", description = "Roles: COMPTABLE (statut EN_ATTENTE + transaction du comptable)")
    public ResponseEntity<String> updateTransaction(@PathVariable("id") Long id,
                                                    @RequestBody TransactionRequestDTO transaction) {
        transactionService.update(id, transaction);
        return ResponseEntity.ok("{\"message\": \"Transaction a bien ete modifiee\"}");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une transaction", description = "Roles: ADMIN")
    public ResponseEntity<Void> deleteTransaction(@PathVariable("id") Long id) {
        transactionService.remove(id);
        return ResponseEntity.noContent().build();
    }
}
