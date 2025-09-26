package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.entity.Files;
import com.example.SecureShareSystem.Users.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileExpiryScheduler {

    private final FilesService filesService;
    private final EmailService emailService;

    // Runs every 5 minutes
    @Scheduled(cron = "0 */5 * * * * ")
    public void checkExpiredFiles() {
        log.info("Running scheduled check for expired files...");

        List<Files> expiredFiles = filesService.findExpiredFiles();

        for (Files file : expiredFiles) {
            try {
                // Send expiry alert
                emailService.sendFileExpiryAlert(file.getOwnerEmail(), file.getFilename());

                // Clean up (e.g., unpin from IPFS, mark as expired in DB, etc.)
                filesService.handleFileExpiry(file);

                log.info("Processed expired file: {}", file.getFilename());
            } catch (Exception e) {
                log.error("Error processing expired file {}", file.getId(), e);
            }
        }
    }
}
