package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.controller.dto.FileDownloadResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileRequestDto;
import com.example.SecureShareSystem.Files.entity.Files;
import io.jsonwebtoken.io.IOException;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface FilesService {

        UUID uploadFile(String ownerEmail, FileRequestDto request) throws IOException, java.io.IOException;

        FileDownloadResponse downloadFile(UUID id) throws IOException, FileNotFoundException;

        byte[] getFileContent(UUID id) throws IOException, FileNotFoundException;

        // Get metadata only
        FileMetaResponse getFileMeta(UUID id) throws FileNotFoundException;

        // List files for lecturer
        List<FileMetaResponse> getFilesByOwner(String ownerEmail);

        // List all files for admin
        List<FileMetaResponse> getAllFiles();

        // Find expired files for scheduler
        List<Files> findExpiredFiles();

        // Handle expiry (scheduler or runtime)
        void handleFileExpiry(Files file);
    }

