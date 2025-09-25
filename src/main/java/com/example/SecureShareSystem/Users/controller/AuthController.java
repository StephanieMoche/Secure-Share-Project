package com.example.SecureShareSystem.Users.controller;

import com.example.SecureShareSystem.Users.controller.dto.ApiResponse;
import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;
import com.example.SecureShareSystem.Users.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Step 1: Validate credentials, generate TOTP, and send via email.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequestDto req) {
        boolean sent = authService.loginSendTotp(req);
        if (!sent) {
            log.warn("Login failed for {} with role {}", req.getEmail(), req.getRole());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid credentials"));
        }
        log.info("TOTP sent to {} with role {}", req.getEmail(), req.getRole());
        return ResponseEntity.ok(new ApiResponse(true, "TOTP sent"));
    }

    /**
     * Step 2: Verify TOTP and issue JWT on success.
     */
    @PostMapping("/verify-totp")
    public ResponseEntity<?> verifyTotp(@RequestBody TotpVerifyRequestDto req) {
        AuthResponseDto resp = authService.verifyTotpAndIssueJwt(req);
        if (resp == null) {
            log.warn("TOTP verification failed for {} with role {}", req.getEmail(), req.getRole());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid code"));
        }
        log.info("JWT issued for {} with role {}", req.getEmail(), req.getRole());
        return ResponseEntity.ok(resp); // token + role
    }

    /**
     * Step 3: Logout (invalidate JWT).
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(@RequestHeader("Authorization") String token) {
        String jwt = token.replace("Bearer ", "");
        authService.logout(jwt);
        log.info("JWT invalidated");
        return ResponseEntity.ok(new ApiResponse(true, "Logged out successfully"));
    }

    /**
     * Simple wrapper for consistent API responses.
     */
    public record ApiResponse(boolean success, String message) {}
}

