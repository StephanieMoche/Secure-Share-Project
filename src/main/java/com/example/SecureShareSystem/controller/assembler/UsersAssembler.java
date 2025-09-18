package com.example.SecureShareSystem.controller.assembler;

import com.example.SecureShareSystem.controller.dto.UsersDto;
import com.example.SecureShareSystem.entity.Users;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class UsersAssembler {
    public UsersDto toDto(Users entity) {
        if (entity == null) {
            return null;
        }
            return new UsersDto()
                    .setId(entity.getId())
                    .setEmail(entity.getEmail())
                    .setRole(entity.getRole());
        }

        public Users toEntity(UsersDto dto) {
            if (dto == null) {
                return null;
            }
            return new Users()
                    .setId(dto.getId())
                    .setEmail(dto.getEmail())
                    .setRole(dto.getRole());
        }
    }

