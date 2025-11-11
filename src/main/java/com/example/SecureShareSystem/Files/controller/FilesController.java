package com.example.SecureShareSystem.Files.controller;

import com.example.SecureShareSystem.Files.controller.dto.FileDownloadResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileRequestDto;
import com.example.SecureShareSystem.Files.service.FilesService;
import com.example.SecureShareSystem.Files.service.MailService;
import com.example.SecureShareSystem.Logs.controller.dto.LogDto;
import com.example.SecureShareSystem.Logs.entity.LogAction;
import com.example.SecureShareSystem.Logs.entity.LogStatus;
import com.example.SecureShareSystem.Logs.service.LogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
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
import java.util.Map;
import java.util.UUID;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FilesController {

    private final FilesService fileService;
    private final LogService logService;
    private final MailService  mailService;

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
            @RequestParam(value = "durationMinutes", required = false) Long durationMinutes,
            @RequestParam(value = "aesKey", required = false) String aesKeyBase64,
            HttpServletRequest request
    ) throws IOException {

        FileRequestDto requestDto = new FileRequestDto();
        requestDto.setFile(file);
        requestDto.setAesMeta(aesMeta);
        requestDto.setMaxDownloads(maxDownloads);
        requestDto.setExpiryDate(expiryDate);
        requestDto.setDurationMinutes(durationMinutes);

        // Upload the file (IPFS + metadata save)
        UUID fileId = fileService.uploadFile(ownerEmail, requestDto);

        if (aesKeyBase64 == null || aesKeyBase64.isBlank()) {
            aesKeyBase64 = extractKeyFromAesMeta(aesMeta);
        }

        // Notify admin (secure one-time key handling)
        mailService.sendFileUploadNotificationWithKey(ownerEmail, fileId, aesKeyBase64);


        logService.saveLog(LogDto.builder()
                .action(LogAction.FILE_UPLOAD)
                .status(LogStatus.SUCCESS)
                .username(ownerEmail)
                .ipAddress(request.getRemoteAddr())
                .details(String.format("Uploaded file '%s' (ID: %s)", file.getOriginalFilename(), id))
                .build());

        return ResponseEntity
                .created(URI.create("/files/" + fileId + "/meta"))
                .body(new ApiResponse(true, "File uploaded successfully. ID: " + fileId));
    }

    /**
     * Helper: safely extract AES key without crashing if structure changes.
     */
    private String extractKeyFromAesMeta(String aesMetaJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> aesMeta = mapper.readValue(aesMetaJson, Map.class);

            Object keyValue = aesMeta.get("key");
            return keyValue != null ? keyValue.toString() : "UNKNOWN_KEY";

        } catch (Exception e) {
            return "UNKNOWN_KEY";
        }
    }

    /**
     * Download encrypted file.
     * Returns encrypted bytes + AES metadata for frontend decryption.
     */

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(
            @PathVariable UUID id,
            @RequestHeader("X-User-Email") String userEmail,
            HttpServletRequest request
    ) throws IOException {
        FileDownloadResponse response = fileService.downloadFile(id);

        // Log successful download
        logService.saveLog(LogDto.builder()
                .action(LogAction.FILE_DOWNLOAD)
                .status(LogStatus.SUCCESS)
                .username(userEmail)
                .ipAddress(request.getRemoteAddr())
                .details("Downloaded file: " + response.getFilename())
                .build());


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
    public ResponseEntity<FileMetaResponse> getMeta(
            @PathVariable UUID id) throws FileNotFoundException {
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