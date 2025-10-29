package com.example.SecureShareSystem.Users.controller;

import com.example.SecureShareSystem.Logs.controller.dto.LogDto;
import com.example.SecureShareSystem.Logs.entity.LogAction;
import com.example.SecureShareSystem.Logs.entity.LogStatus;
import com.example.SecureShareSystem.Logs.service.LogService;
import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;
import com.example.SecureShareSystem.Users.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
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
    private final LogService logService;

    /**
     * Step 1: Validate credentials, generate TOTP, and send via email.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequestDto req, HttpServletRequest request) {
        boolean sent = authService.loginSendTotp(req);

        if (!sent) {
            log.warn("Login failed for {} with role {}", req.getEmail(), req.getRole());

            logService.saveLog(LogDto.builder()
                    .action(LogAction.FAILED_LOGIN)
                    .status(LogStatus.BLOCKED)
                    .username(req.getEmail())
                    .ipAddress(request.getRemoteAddr())
                    .details("Invalid credentials for user with role: " + req.getRole())
                    .build());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid credentials"));
        }

        // Log TOTP sent successfully
        logService.saveLog(LogDto.builder()
                .action(LogAction.LOGIN_ATTEMPT)
                .status(LogStatus.SUCCESS)
                .username(req.getEmail())
                .ipAddress(request.getRemoteAddr())
                .details("TOTP sent to registered email")
                .build());

        log.info("TOTP sent to {} with role {}", req.getEmail(), req.getRole());
        return ResponseEntity.ok(new ApiResponse(true, "TOTP sent"));
    }

    /**
     * Step 2: Verify TOTP and issue JWT on success.
     */
    @PostMapping("/verify-totp")
    public ResponseEntity<?> verifyTotp(@RequestBody TotpVerifyRequestDto req, HttpServletRequest request) {
        AuthResponseDto resp = authService.verifyTotpAndIssueJwt(req);

        if (resp == null) {
            log.warn("TOTP verification failed for {} with role {}", req.getEmail(), req.getRole());

            logService.saveLog(LogDto.builder()
                    .action(LogAction.TOTP_VERIFICATION)
                    .status(LogStatus.FAILED)
                    .username(req.getEmail())
                    .ipAddress(request.getRemoteAddr())
                    .details("Invalid TOTP code entered")
                    .build());

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid code"));
        }

        // Log successful login
        logService.saveLog(LogDto.builder()
                .action(LogAction.TOTP_VERIFICATION)
                .status(LogStatus.SUCCESS)
                .username(req.getEmail())
                .ipAddress(request.getRemoteAddr())
                .details("Successful login, JWT issued for role: " + req.getRole())
                .build());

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

