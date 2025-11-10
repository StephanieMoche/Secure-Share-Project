package com.example.SecureShareSystem.Users.service;

import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;

public interface AuthService {

    LoginResponseDto loginSendTotp(LoginRequestDto request);

/**Input: email + password.
    Flow:
    Look up the user in DB.
    Check password hash matches.
    If valid, generate a TOTP (using TotpUtil).
    Send it to the user’s email (EmailService).
    Return: true if email sent, false if login fails.
    Verify TOTP and return JWT on success.
 */

    AuthResponseDto verifyTotpAndIssueJwt(TotpVerifyRequestDto request);

/**    Input: email + OTP code.
    Flow:
    Validate OTP against user’s stored totpSecret.
    If valid, generate JWT with role claim (via JwtUtil).
    Return AuthResponseDto(jwt, role).
    Return: contains the JWT token for accessing protected endpoints.
 */

    void logout(String jwt);
}
