package com.cda.fintrack.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cda.fintrack.dtos.TransactionValidationResponseDTO;
import com.cda.fintrack.services.TransactionValidationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;

@Controller
@RestController
@RequestMapping(value = "/api/transaction-validations", produces = "application/json")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TransactionValidationController {

    private final TransactionValidationService validationService;

    @GetMapping
    @Operation(summary = "Liste des validations", description = "Roles: MANAGER, ADMIN")
    public ResponseEntity<List<TransactionValidationResponseDTO>> getValidations() {
        return ResponseEntity.ok(validationService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail validation", description = "Roles: MANAGER, ADMIN")
    public ResponseEntity<TransactionValidationResponseDTO> getValidation(@PathVariable("id") Long id) {
        return ResponseEntity.ok(validationService.find(id));
    }
}
