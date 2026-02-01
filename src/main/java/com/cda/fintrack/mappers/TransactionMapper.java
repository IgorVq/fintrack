package com.cda.fintrack.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.cda.fintrack.dtos.TransactionRequestDTO;
import com.cda.fintrack.dtos.TransactionResponseDTO;
import com.cda.fintrack.entites.Transaction;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionMapper {
    @Mapping(target = "createdById", source = "createdBy.id")
    TransactionResponseDTO toDTO(Transaction transaction);
    List<TransactionResponseDTO> toDTO(List<Transaction> transaction);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Transaction toEntity(TransactionRequestDTO dto);
}
