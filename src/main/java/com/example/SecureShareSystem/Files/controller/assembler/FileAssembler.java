package com.example.SecureShareSystem.Files.controller.assembler;

import com.example.SecureShareSystem.Files.controller.dto.FileDownloadResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileRequestDto;
import com.example.SecureShareSystem.Files.entity.FileStatus;
import com.example.SecureShareSystem.Files.entity.Files;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Component
public class FileAssembler {

    /**
     * Convert upload request into Files entity
     */
    public Files toEntity(String ownerEmail, String cid, FileRequestDto request) {
        Instant expiry = null;

        if (request.getExpiryDate() != null) {
            expiry = request.getExpiryDate();
        } else if (request.getDurationMinutes() != null && request.getDurationMinutes() > 0) {
            expiry = Instant.now().plus(Duration.ofMinutes(request.getDurationMinutes()));
        }

        return new Files()
                .setId(UUID.randomUUID())
                .setOwnerEmail(ownerEmail)
                .setCid(cid)
                .setFilename(request.getFile().getOriginalFilename())
                .setSizeBytes(request.getFile().getSize())
                .setAesMeta(request.getAesMeta())
                .setMaxDownloads(request.getMaxDownloads())
                .setExpiryDate(expiry)
                .setDownloadCount(0)
                .setStatus(FileStatus.ACTIVE)
                .setCreatedAt(Instant.now());
    }

    public FileMetaResponse toMetaResponse(Files file) {
        return new FileMetaResponse(
                file.getFilename(),
                file.getSizeBytes(),
                file.getAesMeta(),
                file.getStatus(),
                file.getOwnerEmail(),
                file.getCreatedAt(),
                file.getExpiryDate(),
                file.getDownloadCount(),
                file.getMaxDownloads()
        );
    }

    public FileDownloadResponse toDownloadResponse(Files file, byte[] encryptedFile) {
        return new FileDownloadResponse(
                file.getFilename(),
                file.getSizeBytes(),
                file.getOwnerEmail(),
                file.getStatus(),
                file.getExpiryDate(),
                file.getMaxDownloads(),
                file.getDownloadCount(),
                file.getAesMeta(),
                encryptedFile
        );
    }
}
