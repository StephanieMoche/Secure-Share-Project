package com.example.SecureShareSystem.controller.assembler;

import com.example.SecureShareSystem.controller.dto.UserDto;
import com.example.SecureShareSystem.entity.Users;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class UserAssembler {
    public UserDto toDto(Users entity) {
        if (entity == null) {
            return null;
        }
            return new UserDto()
                    .setId(entity.getId())
                    .setEmail(entity.getEmail())
                    .setRole(entity.getRole());
        }

        public Users toEntity(UserDto dto) {
            if (dto == null) {
                return null;
            }
            return new Users()
                    .setId(dto.getId())
                    .setEmail(dto.getEmail())
                    .setRole(dto.getRole());
        }
    }

