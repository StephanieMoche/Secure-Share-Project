package com.example.SecureShareSystem.Users.controller.dto;

import com.example.SecureShareSystem.Users.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class AuthResponseDto {
    private String jwt;
    private String email;
    private UserRole role;
}
