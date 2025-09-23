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
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(toEmail);
            msg.setSubject("Your SecureShare one-time code");
            msg.setText("Your one-time passcode is: " + totpCode + "\nIt will expire in 90 seconds.");

            try {
                mailSender.send(msg);
                log.info("TOTP email successfully sent to {}", toEmail);
            } catch (MailException e) {
                log.error("Failed to send TOTP email to {}", toEmail, e);
                throw new RuntimeException("Error while sending TOTP email", e);
            }
        }
    }

