package com.example.SecureShareSystem.Files.controller.assembler;

import com.example.SecureShareSystem.Files.controller.dto.FileDownloadResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.entity.Files;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class FileAssembler {

    public FileMetaResponse toMetaResponse(Files entity) {
        return new FileMetaResponse(
                entity.getFilename(),
                entity.getSizeBytes(),
                entity.getAesMeta(),
                entity.getStatus(),
                entity.getOwnerEmail(),
                entity.getCreatedAt(),
                entity.getExpiryDate(),
                entity.getDownloadCount(),
                entity.getMaxDownloads()
        );
    }

    public FileDownloadResponse toDownloadResponse(Files entity, byte[] fileBytes) {
        return new FileDownloadResponse(
                entity.getFilename(),
                entity.getSizeBytes(),
                entity.getOwnerEmail(),
                entity.getStatus(),
                entity.getExpiryDate(),
                entity.getMaxDownloads(),
                entity.getDownloadCount(),
                entity.getAesMeta()
        );
    }
}