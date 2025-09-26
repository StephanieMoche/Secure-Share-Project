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

    // Download a file (returns both metadata + file content)
    FileDownloadResponse downloadFile(UUID id) throws IOException, FileNotFoundException;

    // Get file metadata only (for frontend previews or lists)
    FileMetaResponse getFileMeta(UUID id) throws FileNotFoundException;

    // List files for a specific lecturer (My Files page)
    List<FileMetaResponse> getFilesByOwner(String ownerEmail);

    // Admin: list all files
    List<FileMetaResponse> getAllFiles();

    List<Files> findExpiredFiles();

    void handleFileExpiry(Files files);

}
