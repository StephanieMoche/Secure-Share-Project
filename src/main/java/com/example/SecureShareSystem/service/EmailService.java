package com.example.SecureShareSystem.service;

public interface EmailService {
    void sendTotp(String toEmail, String totpCode);
}
