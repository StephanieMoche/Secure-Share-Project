package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.entity.Files;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Override
    public void sendFileUploadNotification(Files file) {
        String subject = "New File Uploaded";
        String body = String.format("File [%s] was uploaded by %s and stored in IPFS with CID %s.",
                file.getFilename(), file.getOwnerEmail(), file.getCid());
        sendMail(adminEmail, subject, body);
    }

    @Override
    public void sendFileDownloadNotification(Files file) {
        String subject = "File Downloaded";
        String body = String.format("File [%s] by %s was downloaded. Current download count: %d/%d",
                file.getFilename(), file.getOwnerEmail(),
                file.getDownloadCount(), file.getMaxDownloads());
        sendMail(adminEmail, subject, body);
    }

    @Override
    public void sendFileExpiryNotification(Files file) {
        String subject = "File Expired";
        String body = String.format("File [%s] by %s has expired.",
                file.getFilename(), file.getOwnerEmail(), file.getCid());
        sendMail(adminEmail, subject, body);
    }

    private void sendMail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {} with subject [{}]", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}", to, e);
        }
    }

    @Override
    public void sendFileUploadNotificationWithKey(String ownerEmail, UUID fileId, String aesKey) {
        String subject = "🔐 AES Decryption Key for Uploaded File";

        // NOTE: Do NOT log the key
        String body = """
                A new file has been uploaded.

                Uploader: %s
                File ID: %s

                --- Decryption Key (Base64) ---
                %s
                --------------------------------

                ⚠️ SECURITY NOTICE:
                - This key decrypts the file.
                - Do NOT share it publicly.
                - Store securely or import into your secure key manager.
                """.formatted(ownerEmail, fileId, aesKey);

        sendMail(adminEmail, subject, body);
    }
}
