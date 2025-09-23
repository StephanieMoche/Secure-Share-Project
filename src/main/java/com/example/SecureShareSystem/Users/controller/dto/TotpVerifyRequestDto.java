package com.example.SecureShareSystem.Users.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class TotpVerifyRequestDto {
    private String email;
    private String code; // 6-digit code from email
}
