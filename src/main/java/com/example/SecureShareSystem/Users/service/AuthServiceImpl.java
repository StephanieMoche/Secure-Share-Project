package com.example.SecureShareSystem.Users.service;


import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;
import com.example.SecureShareSystem.Users.entity.Users;
import com.example.SecureShareSystem.Users.repository.UserRepository;
import com.example.SecureShareSystem.util.JwtUtil;
import com.example.SecureShareSystem.util.TotpUtil;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

        private final UserRepository userRepository;
        private final EmailService emailService;
        private final JwtUtil jwtUtil;
        private final BCryptPasswordEncoder passwordEncoder;


        @Override
        @Transactional
        public boolean loginSendTotp(LoginRequestDto request) {
            Users user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        log.warn("Login failed for {} (user not found)", request.getEmail());
                        return new AuthException("Invalid email or password");
                    });

            if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                log.warn("Login failed for {} (invalid password)", request.getEmail());
                throw new AuthException("Invalid email or password");
            }

            // ensure user has a TOTP secret
            if (user.getTotpSecret() == null || user.getTotpSecret().isBlank()) {
                String secret = TotpUtil.generateSecret();
                user.setTotpSecret(secret);
                userRepository.save(user);
                log.info("Generated new TOTP secret for {}", request.getEmail());
            }

            // Generate code and send it
            String code = TotpUtil.generateCurrentNumber(user.getTotpSecret());
            emailService.sendTotp(user.getEmail(), code);
            log.info("TOTP email sent to {}", user.getEmail());

            return true;
        }

        @Override
        public AuthResponseDto verifyTotpAndIssueJwt(TotpVerifyRequestDto request) {
            Users user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        log.warn("TOTP verification failed: user not found ({})", request.getEmail());
                        return new TotpException("Invalid TOTP verification request");
                    });

            boolean ok = TotpUtil.verifyCode(user.getTotpSecret(), request.getCode(), 1); // window=1
            if (!ok) {
                log.warn("Invalid TOTP code for {}", request.getEmail());
                throw new TotpException("Invalid TOTP code");
            }

            // create JWT
            String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
            log.info("JWT issued for {}", user.getEmail());
            return new AuthResponseDto(token, user.getRole());
        }

        // Custom Exceptions (could also be placed in their own files)
        public static class AuthException extends RuntimeException {
            public AuthException(String message) {
                super(message);
            }
        }

        public static class TotpException extends RuntimeException {
            public TotpException(String message) {
                super(message);
            }
        }
}
