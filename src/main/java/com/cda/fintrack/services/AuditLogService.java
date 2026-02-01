package com.cda.fintrack.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cda.fintrack.dtos.AuditLogResponseDTO;
import com.cda.fintrack.entites.AuditLog;
import com.cda.fintrack.entites.AuditAction;
import com.cda.fintrack.entites.AuditEntityType;
import com.cda.fintrack.entites.User;
import com.cda.fintrack.repositories.AuditLogRepository;
import com.cda.fintrack.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public List<AuditLogResponseDTO> findAll() {
        return auditLogRepository.findAllByOrderByIdDesc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AuditLogResponseDTO find(Long id) {
        AuditLog log = auditLogRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audit log not found"));
        return toDTO(log);
    }

    public void logWithUser(User user,
                            AuditAction action,
                            AuditEntityType entityType,
                            Long entityId,
                            String details) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setAction(action.name());
        log.setEntityType(entityType.name());
        log.setEntityId(entityId);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    public void logCurrentUser(AuditAction action,
                               AuditEntityType entityType,
                               Long entityId,
                               String details) {
        logWithUser(getCurrentUserOrNull(), action, entityType, entityId, details);
    }

    public void logByEmail(String email,
                           AuditAction action,
                           AuditEntityType entityType,
                           Long entityId,
                           String details) {
        User user = null;
        if (email != null) {
            user = userRepository.findByEmail(email).orElse(null);
        }
        logWithUser(user, action, entityType, entityId, details);
    }

    private AuditLogResponseDTO toDTO(AuditLog log) {
        Long userId = log.getUser() != null ? log.getUser().getId() : null;
        return new AuditLogResponseDTO(
                log.getId(),
                userId,
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getDetails(),
                log.getCreatedAt()
        );
    }

    private User getCurrentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email).orElse(null);
    }
}
