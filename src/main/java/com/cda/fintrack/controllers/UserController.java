package com.cda.fintrack.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cda.fintrack.dtos.UserRequestDTO;
import com.cda.fintrack.dtos.UserResponseDTO;
import com.cda.fintrack.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;

@Controller
@RestController
@RequestMapping(value = "/api/users", produces = "application/json")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Liste des utilisateurs", description = "Roles: ADMIN")
    public ResponseEntity<List<UserResponseDTO>> getUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail utilisateur", description = "Roles: ADMIN")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable("id") Long id) {
        return ResponseEntity.ok(userService.find(id));
    }

    @PostMapping
    @Operation(summary = "Créer un utilisateur", description = "Roles: ADMIN")
    public ResponseEntity<UserResponseDTO> addUser(@RequestBody UserRequestDTO user) {
        UserResponseDTO created = userService.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .location(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(created.id())
                        .toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un utilisateur", description = "Roles: ADMIN")
    public ResponseEntity<String> updateUser(@PathVariable("id") Long id, @RequestBody UserRequestDTO user) {
        userService.update(id, user);
        return ResponseEntity.ok("{\"message\": \"Utilisateur a bien ete modifie\"}");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur", description = "Roles: ADMIN")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        userService.remove(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/disable")
    @Operation(summary = "Désactiver un utilisateur", description = "Roles: ADMIN")
    public ResponseEntity<Void> disableUser(@PathVariable("id") Long id) {
        userService.disable(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/enable")
    @Operation(summary = "Activer un utilisateur", description = "Roles: ADMIN")
    public ResponseEntity<Void> enableUser(@PathVariable("id") Long id) {
        userService.enable(id);
        return ResponseEntity.noContent().build();
    }
}
