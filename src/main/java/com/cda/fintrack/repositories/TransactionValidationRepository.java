package com.cda.fintrack.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cda.fintrack.entites.TransactionValidation;

public interface TransactionValidationRepository extends JpaRepository<TransactionValidation, Long> {
}
