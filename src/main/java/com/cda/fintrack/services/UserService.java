package com.cda.fintrack.services;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cda.fintrack.dtos.UserRequestDTO;
import com.cda.fintrack.dtos.UserResponseDTO;
import com.cda.fintrack.entites.AuditAction;
import com.cda.fintrack.entites.AuditEntityType;
import com.cda.fintrack.entites.User;
import com.cda.fintrack.mappers.UserMapper;
import com.cda.fintrack.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public List<UserResponseDTO> findAll() {
        List<User> users = userRepository.findAll();
        return userMapper.toDTO(users);
    }

    public UserResponseDTO find(Long id) {
        Objects.requireNonNull(id, "id");
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return userMapper.toDTO(user);
    }

    public void update(Long id, UserRequestDTO user) {
        Objects.requireNonNull(id, "id");
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        if (user.email() != null) {
            userRepository.findByEmail(user.email()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
                }
            });
        }
        User userToUpdate = userMapper.toEntity(user);
        if (userToUpdate.getActif() == null) {
            userToUpdate.setActif(true);
        }
        if (userToUpdate.getPassword() != null && !userToUpdate.getPassword().isBlank()) {
            userToUpdate.setPassword(passwordEncoder.encode(userToUpdate.getPassword()));
        }
        userToUpdate.setId(id);
        userRepository.save(userToUpdate);
    }

    public UserResponseDTO save(UserRequestDTO user) {
        if (user.email() != null && userRepository.findByEmail(user.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        User userToSave = userMapper.toEntity(user);
        if (userToSave.getActif() == null) {
            userToSave.setActif(true);
        }
        if (userToSave.getPassword() != null && !userToSave.getPassword().isBlank()) {
            userToSave.setPassword(passwordEncoder.encode(userToSave.getPassword()));
        }
        User saved = userRepository.save(userToSave);
        auditLogService.logCurrentUser(
                AuditAction.USER_CREATED,
                AuditEntityType.USER,
                saved.getId(),
                "User created");
        return userMapper.toDTO(saved);
    }

    public void remove(Long id) {
        Objects.requireNonNull(id, "id");
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        userRepository.deleteById(id);
    }

    public void disable(Long id) {
        Objects.requireNonNull(id, "id");
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setActif(false);
        userRepository.save(user);
        auditLogService.logCurrentUser(
                AuditAction.USER_DISABLED,
                AuditEntityType.USER,
                user.getId(),
                "User disabled");
    }

    public void enable(Long id) {
        Objects.requireNonNull(id, "id");
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setActif(true);
        userRepository.save(user);
    }
}
