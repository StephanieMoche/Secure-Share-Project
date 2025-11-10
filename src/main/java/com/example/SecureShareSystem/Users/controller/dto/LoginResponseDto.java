package com.example.SecureShareSystem.Users.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDto {
    private boolean success;
    private boolean needsTotp;
    private String message;
}