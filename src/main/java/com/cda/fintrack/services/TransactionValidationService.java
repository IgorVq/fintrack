package com.cda.fintrack.services;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cda.fintrack.dtos.TransactionValidationResponseDTO;
import com.cda.fintrack.entites.TransactionValidation;
import com.cda.fintrack.mappers.TransactionValidationMapper;
import com.cda.fintrack.repositories.TransactionValidationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionValidationService {

    private final TransactionValidationRepository validationRepository;
    private final TransactionValidationMapper validationMapper;

    public List<TransactionValidationResponseDTO> findAll() {
        List<TransactionValidation> validations = validationRepository.findAll();
        return validationMapper.toDTO(validations);
    }

    public TransactionValidationResponseDTO find(Long id) {
        Objects.requireNonNull(id, "id");
        TransactionValidation validation = validationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Validation not found"));
        return validationMapper.toDTO(validation);
    }
}
