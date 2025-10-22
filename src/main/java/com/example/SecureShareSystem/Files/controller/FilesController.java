package com.example.SecureShareSystem.Files.controller;

import com.example.SecureShareSystem.Files.controller.dto.FileDownloadResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileRequestDto;
import com.example.SecureShareSystem.Files.service.FilesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.SecureShareSystem.Users.controller.dto.ApiResponse;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FilesController {

    private final FilesService fileService;

    /**
     * Upload encrypted file
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> upload(
            @RequestParam("ownerEmail") String ownerEmail,
            @RequestParam("file") MultipartFile file,
            @RequestParam("aesMeta") String aesMeta,
            @RequestParam(value = "maxDownloads", required = false) Integer maxDownloads,
            @RequestParam(value = "expiryDate", required = false) Instant expiryDate,
            @RequestParam(value = "durationMinutes", required = false) Long durationMinutes
    ) throws IOException {

        FileRequestDto request = new FileRequestDto();
        request.setFile(file);
        request.setAesMeta(aesMeta);
        request.setMaxDownloads(maxDownloads);
        request.setExpiryDate(expiryDate);
        request.setDurationMinutes(durationMinutes);

        UUID id = fileService.uploadFile(ownerEmail, request);

        return ResponseEntity
                .created(URI.create("/files/" + id + "/meta"))
                .body(new ApiResponse(true, "File uploaded successfully. ID: " + id));
    }

    /**
     * Download encrypted file.
     * Returns encrypted bytes + AES metadata for frontend decryption.
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID id) throws IOException {
        FileDownloadResponse response = fileService.downloadFile(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + response.getFilename() + "\"")
                .header("X-AES-Meta", response.getAesMeta())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(response.getEncryptedFile());
    }

    /**
     * Get file metadata only (used for preview/lists)
     */
    @GetMapping("/{id}/meta")
    public ResponseEntity<FileMetaResponse> getMeta(@PathVariable UUID id) throws FileNotFoundException {
        return ResponseEntity.ok(fileService.getFileMeta(id));
    }

    /**
     * Lecturer: get all files uploaded by this user
     */
    @GetMapping("/owner/{email}")
    public ResponseEntity<List<FileMetaResponse>> getByOwner(@PathVariable String email) {
        return ResponseEntity.ok(fileService.getFilesByOwner(email));
    }

    /**
     * Admin: get all files in the system
     */
    @GetMapping
    public ResponseEntity<List<FileMetaResponse>> getAll() {
        return ResponseEntity.ok(fileService.getAllFiles());
    }
}