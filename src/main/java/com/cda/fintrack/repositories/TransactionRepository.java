package com.cda.fintrack.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cda.fintrack.entites.Transaction;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByDateOperationBetween(LocalDate start, LocalDate end);
}
