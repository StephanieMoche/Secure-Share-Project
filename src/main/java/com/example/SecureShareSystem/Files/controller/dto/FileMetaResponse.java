package com.example.SecureShareSystem.Files.controller.dto;

import com.example.SecureShareSystem.Files.entity.FileStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class FileMetaResponse {
    private UUID id;
    private String filename;
    private long sizeBytes;
    private String aesMeta;
    private FileStatus status;
    private String ownerEmail;
    private Instant createdAt;
    private Instant expiryDate;
    private Integer downloadCount;
    private Integer maxDownloads;

    public int getRemainingDownloads() {
        return maxDownloads - downloadCount;
    }
}
