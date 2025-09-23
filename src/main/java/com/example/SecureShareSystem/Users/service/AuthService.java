package com.example.SecureShareSystem.Users.service;

import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;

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
