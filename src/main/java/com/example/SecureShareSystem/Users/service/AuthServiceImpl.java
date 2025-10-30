package com.example.SecureShareSystem.Users.service;


import com.example.SecureShareSystem.Users.controller.dto.AuthResponseDto;
import com.example.SecureShareSystem.Users.controller.dto.LoginRequestDto;
import com.example.SecureShareSystem.Users.controller.dto.TotpVerifyRequestDto;
import com.example.SecureShareSystem.Users.entity.Users;
import com.example.SecureShareSystem.Users.repository.UserRepository;
import com.example.SecureShareSystem.exception.AuthException;
import com.example.SecureShareSystem.exception.TotpException;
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
        Users user = userRepository.findByEmailAndRole(request.getEmail(), request.getRole())
                .orElseThrow(() -> {
                    log.warn("Login failed for {} with role {} (user not found)", request.getEmail(), request.getRole());
                    return new AuthException("Invalid email, password or role");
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
            log.info("Generated TOTP for {}", request.getEmail());
        }

        // Generate code and send it
        String code = TotpUtil.generateCurrentNumber(user.getTotpSecret());
        emailService.sendTotp(user.getEmail(), code);
        log.info("TOTP email sent to {}", user.getEmail());

        return true;
    }

    @Override
    public AuthResponseDto verifyTotpAndIssueJwt(TotpVerifyRequestDto request) {
        Users user = userRepository.findByEmailAndRole(request.getEmail(), request.getRole())
                .orElseThrow(() -> {
                    log.warn("TOTP verification failed: user not found ({}, role={})", request.getEmail(), request.getRole());
                    return new TotpException("Invalid TOTP verification request");
                });

        boolean ok = TotpUtil.verifyCode(user.getTotpSecret(), request.getCode(), 3); // window=1
        if (!ok) {
            log.warn("Invalid TOTP code for {}", request.getEmail());
            throw new TotpException("Invalid TOTP code");
        }

        // clear code once user is verified
        user.setTotpSecret(null);
        userRepository.save(user);

        // create JWT (embed role claim)
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        log.info("JWT issued for {} with role {}", user.getEmail(), user.getRole());

        return new AuthResponseDto(token, user.getRole());
    }

    @Override
    public void logout(String jwt) {
        log.info("Logout called for token: {}", jwt);
        // For demo: JWTs are stateless, so no server-side invalidation
    }
}
