package com.cda.fintrack.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cda.fintrack.dtos.AuditLogResponseDTO;
import com.cda.fintrack.services.AuditLogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;

@Controller
@RestController
@RequestMapping(value = "/api/audit-logs", produces = "application/json")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @Operation(summary = "Liste des audit logs", description = "Roles: ADMIN")
    public ResponseEntity<List<AuditLogResponseDTO>> getLogs() {
        return ResponseEntity.ok(auditLogService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail audit log", description = "Roles: ADMIN")
    public ResponseEntity<AuditLogResponseDTO> getLog(@PathVariable("id") Long id) {
        return ResponseEntity.ok(auditLogService.find(id));
    }
}
