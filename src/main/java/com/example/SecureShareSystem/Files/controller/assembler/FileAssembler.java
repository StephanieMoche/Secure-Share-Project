package com.example.SecureShareSystem.Files.controller.assembler;

import com.example.SecureShareSystem.Files.controller.dto.FileDownloadResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileRequestDto;
import com.example.SecureShareSystem.Files.entity.FileStatus;
import com.example.SecureShareSystem.Files.entity.Files;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class FileAssembler {

    public Files toEntity(String ownerEmail, String cid, FileRequestDto request) {
        return new Files()
                .setId(UUID.randomUUID())
                .setOwnerEmail(ownerEmail)
                .setCid(cid)
                .setFilename(request.getFile().getOriginalFilename())
                .setSizeBytes(request.getFile().getSize())
                .setAesMeta(request.getAesMeta())
                .setMaxDownloads(request.getMaxDownloads())
                .setExpiryDate(request.getExpiryDate())
                .setDownloadCount(0)
                .setStatus(FileStatus.ACTIVE);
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

    public FileDownloadResponse toDownloadResponse(Files file, byte[] content) {
        return new FileDownloadResponse(
                file.getFilename(),
                file.getSizeBytes(),
                file.getOwnerEmail(),
                file.getStatus(),
                file.getExpiryDate(),
                file.getMaxDownloads(),
                file.getDownloadCount(),
                file.getAesMeta()
        );
    }
}
