package com.example.SecureShareSystem.Users.service;

public interface EmailService {
    void sendTotp(String toEmail, String totpCode);
}
