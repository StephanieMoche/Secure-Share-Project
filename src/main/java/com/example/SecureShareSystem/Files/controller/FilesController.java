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
     * Upload file (multipart/form-data)
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> upload(
            @RequestParam("ownerEmail") String ownerEmail,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "aesMeta", required = false) String aesMeta,
            @RequestParam(value = "maxDownloads", required = false) Integer maxDownloads,
            @RequestParam(value = "expiryDate", required = false) Instant expiryDate
    ) throws IOException {

        FileRequestDto request = new FileRequestDto()
                .setFile(file)
                .setAesMeta(aesMeta)
                .setMaxDownloads(maxDownloads)
                .setExpiryDate(expiryDate);

        UUID id = fileService.uploadFile(ownerEmail, request);

        return ResponseEntity
                .created(URI.create("/files/" + id + "/meta"))
                .body(new ApiResponse(true, "File uploaded successfully. ID: " + id));
    }

    /**
     * Download: stream bytes directly in HTTP response (metadata separate)
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<FileDownloadResponse> download(@PathVariable UUID id) throws IOException {
        // fetch metadata so we can set a sensible filename in Content-Disposition
        FileMetaResponse meta = fileService.getFileMeta(id);

        // fetch actual content (service does expiry/download-limit checks + updates count)
        FileDownloadResponse content = fileService.downloadFile(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);
    }

    /**
     * Metadata only (used for listing / preview)
     */
    @GetMapping("/{id}/meta")
    public ResponseEntity<FileMetaResponse> getMeta(@PathVariable UUID id) throws Exception {
        return ResponseEntity.ok(fileService.getFileMeta(id));
    }

    /**
     * Lecturer: list files belonging to an owner
     */
    @GetMapping("/owner/{email}")
    public ResponseEntity<List<FileMetaResponse>> getByOwner(@PathVariable String email) {
        return ResponseEntity.ok(fileService.getFilesByOwner(email));
    }

    /**
     * Admin: list all files
     */
    @GetMapping
    public ResponseEntity<List<FileMetaResponse>> getAll() {
        return ResponseEntity.ok(fileService.getAllFiles());
    }
}