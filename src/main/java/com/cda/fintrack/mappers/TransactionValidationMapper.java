package com.cda.fintrack.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.cda.fintrack.dtos.TransactionValidationResponseDTO;
import com.cda.fintrack.entites.TransactionValidation;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionValidationMapper {
    @Mapping(target = "transactionId", source = "transaction.id")
    @Mapping(target = "validatorId", source = "validator.id")
    TransactionValidationResponseDTO toDTO(TransactionValidation validation);
    List<TransactionValidationResponseDTO> toDTO(List<TransactionValidation> validation);
}
