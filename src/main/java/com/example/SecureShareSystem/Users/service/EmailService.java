package com.example.SecureShareSystem.Users.service;


public interface EmailService {

    void sendTotp(String toEmail, String totpCode);

    void sendFileExpiryAlert(String toEmail, String filename);

    void sendUploadConfirmation(String toEmail, String filename);


}
