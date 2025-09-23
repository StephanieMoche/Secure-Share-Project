package com.example.SecureShareSystem.Users.controller;

import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;
import com.example.SecureShareSystem.Users.service.AuthService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@AllArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto req) {
        boolean sent = authService.loginSendTotp(req);
        if (!sent) {
            log.warn("Login failed for {}", req.getEmail());
            return ResponseEntity.status(401).body(new ApiResponse(false, "Invalid credentials"));
        }
        log.info("TOTP sent to {}", req.getEmail());
        return ResponseEntity.ok(new ApiResponse(true, "TOTP sent"));
    }


    @PostMapping("/verify-totp")
    public ResponseEntity<?> verifyTotp(@RequestBody TotpVerifyRequestDto req) {
        AuthResponseDto resp = authService.verifyTotpAndIssueJwt(req);
        if (resp == null) {
            log.warn("TOTP verification failed for {}", req.getEmail());
            return ResponseEntity.status(401).body(new ApiResponse(false, "Invalid code"));
        }
        log.info("JWT issued for {}", req.getEmail());
        return ResponseEntity.ok(resp);
    }

//    @PostMapping("/auth/generate-otp")
//    public ResponseEntity<String> generateOtp(@RequestParam String email) {
//        try {
//            boolean sent = authService.sendOtp(email);
//            if (sent) {
//                return ResponseEntity.ok("OTP sent successfully");
//            } else {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email not registered or OTP sending failed");
//            }
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while sending OTP");
//        }
//    }



    // Small record for consistent API responses
    public record ApiResponse(boolean success, String message) {}
}

