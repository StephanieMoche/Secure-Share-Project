package com.example.SecureShareSystem.Files.controller;

import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.service.FilesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FilesController {

    private final FilesService fileService;

    @PostMapping
    public ResponseEntity<Void> upload(
            @RequestParam("ownerEmail") String ownerEmail,
            @RequestParam("file") MultipartFile file,
            @RequestParam("aesMeta") String aesMeta,
            @RequestParam(value = "maxDownloads", defaultValue = "1") int maxDownloads,
            @RequestParam(value = "expiryDate", required = false) Instant expiryDate
    ) throws IOException {
        UUID id = fileService.uploadFile(ownerEmail, file, aesMeta, maxDownloads, expiryDate);

        // return 201 Created with Location header pointing to metadata endpoint
        return ResponseEntity
                .created(URI.create("/files/" + id + "/meta"))
                .build();
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable UUID id) throws IOException {
        byte[] content = fileService.downloadFile(id);
        FileMetaResponse meta = fileService.getFileMeta(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + meta.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);
    }

    @GetMapping("/{id}/meta")
    public ResponseEntity<FileMetaResponse> getMeta(@PathVariable UUID id) throws FileNotFoundException {
        return ResponseEntity.ok(fileService.getFileMeta(id));
    }
}