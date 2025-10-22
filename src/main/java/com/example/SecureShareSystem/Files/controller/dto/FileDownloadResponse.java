package com.example.SecureShareSystem.Files.controller.dto;

import com.example.SecureShareSystem.Files.entity.FileStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class FileDownloadResponse {
        private String filename;
        private long sizeBytes;
        private String ownerEmail;
        private FileStatus status;
        private Instant expiryDate;
        private Integer maxDownloads;
        private Integer downloadCount;
        private String aesMeta;
        private byte[] encryptedFile;
    }
