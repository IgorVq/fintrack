package com.cda.fintrack.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.cda.fintrack.dtos.UserRequestDTO;
import com.cda.fintrack.dtos.UserResponseDTO;
import com.cda.fintrack.entites.User;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    UserResponseDTO toDTO(User user);
    List<UserResponseDTO> toDTO(List<User> user);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(UserRequestDTO dto);
}
