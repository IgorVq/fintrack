package com.cda.fintrack.dtos;

import java.time.LocalDateTime;

public record AuditLogResponseDTO(
    Long id,
    Long userId,
    String action,
    String entityType,
    Long entityId,
    String details,
    LocalDateTime createdAt
) {
}
