package com.cda.fintrack.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;

import com.cda.fintrack.dtos.ReportResponseDTO;
import com.cda.fintrack.services.ReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;

@Controller
@RestController
@RequestMapping(value = "/api/reports", produces = "application/json")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ReportService reportQueryService;

    @GetMapping
    @Operation(summary = "Générer un report", description = "Roles: MANAGER, ADMIN")
    public ResponseEntity<ReportResponseDTO> getReport(
        @RequestParam("start")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate start,
        @RequestParam("end")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate end) {
        return ResponseEntity.ok(reportQueryService.generate(start, end));
    }
}
