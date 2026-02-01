package com.cda.fintrack.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import com.cda.fintrack.entites.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findAllByOrderByIdDesc();
}
