package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.entity.FileStatus;
import com.example.SecureShareSystem.Files.entity.Files;
import com.example.SecureShareSystem.Files.repository.FileRepository;
import io.jsonwebtoken.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FilesServiceImpl implements FilesService {

    private final FileRepository fileRepository;

    @Override
    public UUID uploadFile(String ownerEmail,
                           MultipartFile file,
                           String aesMeta,
                           int maxDownloads,
                           Instant expiryDate) throws IOException {
        UUID fileId = UUID.randomUUID();

        Files record = new Files()
                .setId(fileId)
                .setOwnerEmail(ownerEmail)
                .setCid("pending-cid") // will integrate IPFS later
                .setFilename(file.getOriginalFilename())
                .setSizeBytes(file.getSize())
                .setMaxDownloads(maxDownloads)
                .setDownloadCount(0)
                .setExpiryDate(expiryDate != null ? expiryDate : Instant.now().plusSeconds(3600)) // default: 1h
                .setEncryptionMetadata(aesMeta)
                .setStatus(FileStatus.ACTIVE);

        fileRepository.save(record);
        return fileId;
    }

    @Override
    public byte[] downloadFile(UUID id) throws IOException {
        Optional<Files> recordOpt = fileRepository.findById(id);
        if (recordOpt.isEmpty()) {
            throw new RuntimeException("File not found");
        }

        Files record = recordOpt.get();

        // Check expiry
        if (Instant.now().isAfter(record.getExpiryDate())) {
            record.setStatus(FileStatus.EXPIRED);
            fileRepository.save(record);
            throw new RuntimeException("File expired");
        }

        // Check max downloads
        if (record.getDownloadCount() >= record.getMaxDownloads()) {
            record.setStatus(FileStatus.EXPIRED);
            fileRepository.save(record);
            throw new RuntimeException("Max downloads reached");
        }

        // Increment download count
        record.setDownloadCount(record.getDownloadCount() + 1);
        fileRepository.save(record);

        // In real IPFS integration, fetch using record.getCid().
        // For now return a dummy file.
        return ("Encrypted file content for " + id).getBytes();
    }

    @Override
    public FileMetaResponse getFileMeta(UUID id) {
        Files record = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        return new FileMetaResponse(
                record.getFilename(),
                record.getEncryptionMetadata(),
                record.getStatus(),
                record.getOwnerEmail()
        );
    }
}