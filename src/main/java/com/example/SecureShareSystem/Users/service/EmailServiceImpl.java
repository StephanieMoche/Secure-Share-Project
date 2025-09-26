package com.example.SecureShareSystem.Users.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;


    @Override
    public void sendTotp(String toEmail, String totpCode) {
        sendEmail(
                toEmail,
                "Your SecureShare one-time code",
                "Your one-time passcode is: " + totpCode + "\n It will expire in 30 seconds."
        );
    }

    @Override
    public void sendFileExpiryAlert(String toEmail, String filename) {
        sendEmail(
                toEmail,
                "File Expired - SecureShare",
                "The file \"" + filename + "\" has expired and is no longer available."
        );
    }

    @Override
    public void sendUploadConfirmation(String toEmail, String filename) {
        sendEmail(
                toEmail,
                "File Upload Confirmation - SecureShare",
                "Your file \"" + filename + "\" was uploaded successfully and is now available for sharing."
        );
    }

    private void sendEmail(String toEmail, String subject, String body) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(toEmail);
        msg.setSubject(subject);
        msg.setText(body);

        try {
            mailSender.send(msg);
            log.info("Email [{}] successfully sent to {}", subject, toEmail);
        } catch (MailException e) {
            log.error("Failed to send email [{}] to {}", subject, toEmail, e);
            throw new RuntimeException("Error while sending email", e);
        }
    }
}
