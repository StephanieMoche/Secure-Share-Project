package com.example.SecureShareSystem.Files.controller.dto;

import com.example.SecureShareSystem.Files.entity.FileStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FileMetaResponse {
    private String filename;
    private String encryptionMetadata;
    private FileStatus status;
    private String ownerEmail;
}
