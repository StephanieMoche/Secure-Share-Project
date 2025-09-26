package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.entity.Files;

public interface MailService {
    void sendFileUploadNotification(Files file);
    void sendFileDownloadNotification(Files file);
    void sendFileExpiryNotification(Files file);
}