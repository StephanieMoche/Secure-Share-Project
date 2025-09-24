package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import io.jsonwebtoken.io.IOException;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.time.Instant;
import java.util.UUID;

public interface FilesService {
    UUID uploadFile(String ownerEmail, MultipartFile file, String aesMeta, int maxDownloads, Instant expiryDate) throws IOException, java.io.IOException;

    byte[] downloadFile(UUID id) throws IOException, java.io.IOException;

    FileMetaResponse getFileMeta(UUID id) throws FileNotFoundException;
}
