package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.entity.Files;

import java.util.UUID;

public interface MailService {
    void sendFileUploadNotification(Files file);
    void sendFileDownloadNotification(Files file);
    void sendFileExpiryNotification(Files file);
    void sendFileUploadNotificationWithKey(String ownerEmail, UUID fileId, String aesKey);
}