package com.cda.fintrack.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swagger.v3.oas.annotations.Operation;

@Controller
@RequestMapping(value = "/", produces = "application/json")
public class HelloController {

    @GetMapping
    @Operation(summary = "Health check", description = "Public")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("{\"message\":\"FinTrack API\"}");
    }
}
