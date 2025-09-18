package com.example.SecureShareSystem.service;

import com.example.SecureShareSystem.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.controller.dto.TotpVerifyRequestDto;

public interface AuthService {
    /**
     * Validate credentials, generate/send a TOTP to user's email.
     * Returns true if credentials valid and email sent.
     */
    boolean loginSendTotp(LoginRequestDto request);

    /**
     * Verify TOTP and return JWT on success.
     */
    AuthResponseDto verifyTotpAndIssueJwt(TotpVerifyRequestDto request);

}
