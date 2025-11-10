package com.example.SecureShareSystem.Users.service;


import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;
import com.example.SecureShareSystem.Users.entity.Users;
import com.example.SecureShareSystem.Users.repository.UserRepository;
import com.example.SecureShareSystem.exception.AuthException;
import com.example.SecureShareSystem.util.JwtUtil;
import com.github.benmanes.caffeine.cache.Cache;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Slf4j
@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;
    private final Cache<String, String> otpCache;

    @Override
    @Transactional
    public LoginResponseDto loginSendTotp(LoginRequestDto request) {

        Users user = userRepository.findByEmailAndRole(request.getEmail(), request.getRole())
                .orElseThrow(() -> new AuthException("Invalid email, password, or role"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthException("Invalid email or password");
        }

        // Generate 6-digit OTP
        String otp = String.format("%06d", new SecureRandom().nextInt(999999));

        // Store in cache (replaces DB)
        otpCache.put(user.getEmail(), otp);

        // Send Email
        emailService.sendTotp(user.getEmail(), otp);
        log.info("OTP sent to {}", user.getEmail());

        return new LoginResponseDto(true, true, "OTP sent to email");
    }

    @Override
    public AuthResponseDto verifyTotpAndIssueJwt(TotpVerifyRequestDto request) {

        // Retrieve OTP from cache
        String cachedOtp = otpCache.getIfPresent(request.getEmail());

        if (cachedOtp == null || !cachedOtp.equals(request.getCode())) {
            log.warn("Invalid or expired OTP for {}", request.getEmail());
            return null;
        }

        // Clear OTP after successful verification
        otpCache.invalidate(request.getEmail());

        Users user = userRepository.findByEmailAndRole(request.getEmail(), request.getRole())
                .orElseThrow(() -> new AuthException("User not found after OTP verification"));

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new AuthResponseDto()
                .setJwt(token)
                .setEmail(user.getEmail())
                .setRole(user.getRole());
    }

    @Override
    public void logout(String jwt) {
        log.info("Logout called for token: {}", jwt);
        // For demo: JWTs are stateless, so no server-side invalidation
    }
}
