package com.example.SecureShareSystem.security;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

        private final Key key;
        private final long expirationSeconds;

        public JwtUtil(
                @Value("${app.jwt.secret}") String secret,
                @Value("${app.jwt.expirationSeconds:3600}") long expirationSeconds) {
            this.key = Keys.hmacShaKeyFor(secret.getBytes());
            this.expirationSeconds = expirationSeconds;
        }

        public String generateToken(String subject, String role) {
            long now = System.currentTimeMillis();
            return Jwts.builder()
                    .setSubject(subject)
                    .claim("role", role)
                    .setIssuedAt(new Date(now))
                    .setExpiration(new Date(now + (expirationSeconds * 1000)))
                    .signWith(key, SignatureAlgorithm.HS256)
                    .compact();
        }

        public boolean isTokenValid(String token) {
            try {
                validateToken(token);
                return true;
            } catch (JwtException | IllegalArgumentException e) {
                return false;
            }
        }

        public Jws<Claims> validateToken(String token) {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
        }

        public String getSubject(String token) {
            return validateToken(token).getBody().getSubject();
        }

        public String getRole(String token) {
            return validateToken(token).getBody().get("role", String.class);
        }
}

