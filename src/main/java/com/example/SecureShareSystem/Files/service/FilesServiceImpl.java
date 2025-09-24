package com.example.SecureShareSystem.Files.service;


import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.entity.FileStatus;
import com.example.SecureShareSystem.Files.entity.Files;
import com.example.SecureShareSystem.Files.repository.FileRepository;
import com.example.SecureShareSystem.exception.DownloadLimitReachedException;
import com.example.SecureShareSystem.exception.FileExpiredException;
import com.example.SecureShareSystem.ipfs.PinataClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilesServiceImpl implements FilesService {

    private final FileRepository fileRepository;
    private final PinataClient pinataClient;

    @Override
    public UUID uploadFile(String ownerEmail,
                           MultipartFile file,
                           String encryptionMetadata,
                           int maxDownloads,
                           Instant expiryDate) throws IOException {

        // Upload to Pinata
        String cid = pinataClient.uploadFile(file);

        // Save metadata in PostgreSQL
        Files record = new Files()
                .setId(UUID.randomUUID())
                .setOwnerEmail(ownerEmail)
                .setFilename(file.getOriginalFilename())
                .setCid(cid)
                .setEncryptionMetadata(encryptionMetadata)
                .setMaxDownloads(maxDownloads)
                .setExpiryDate(expiryDate)
                .setDownloadCount(0)
                .setStatus(FileStatus.ACTIVE);

        fileRepository.save(record);
        log.info("File [{}] uploaded successfully by {} with CID {}", record.getFilename(), ownerEmail, cid);

        return record.getId();
    }

    @Override
    @Transactional
    public byte[] downloadFile(UUID id) throws IOException {
        Files meta = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File with ID " + id + " not found"));

        // Expiry check
        if (meta.getExpiryDate() != null && meta.getExpiryDate().isBefore(Instant.now())) {
            log.warn("File [{}] with CID {} expired at {}", meta.getFilename(), meta.getCid(), meta.getExpiryDate());
            handleFileExpiry(meta);
            throw new FileExpiredException("File has expired");
        }

        // Download limit check
        if (meta.getDownloadCount() >= meta.getMaxDownloads()) {
            log.warn("File [{}] with CID {} exceeded max downloads ({})",
                    meta.getFilename(), meta.getCid(), meta.getMaxDownloads());
            handleFileExpiry(meta);
            throw new DownloadLimitReachedException("Download limit reached");
        }

        // Fetch file from Pinata
        byte[] content;
        try {
            content = pinataClient.fetchFile(meta.getCid());
        } catch (IOException e) {
            log.error("Error fetching file [{}] with CID {}", meta.getFilename(), meta.getCid(), e);
            throw e;
        }

        // Update download count AFTER successful fetch
        meta.setDownloadCount(meta.getDownloadCount() + 1);
        fileRepository.save(meta);
        log.info("File [{}] downloaded successfully. Download count = {}", meta.getFilename(), meta.getDownloadCount());

        return content;
    }

    @Override
    public FileMetaResponse getFileMeta(UUID id) throws FileNotFoundException {
        Files record = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File with ID " + id + " not found"));

        return new FileMetaResponse(
                record.getFilename(),
                record.getEncryptionMetadata(),
                record.getStatus(),
                record.getOwnerEmail()
        );
    }

    /**
     * Handle file expiry/cleanup (set status EXPIRED + unpin).
     * We keep record in DB for audit purposes (no delete).
     */
    private void handleFileExpiry(Files meta) {
        meta.setStatus(FileStatus.EXPIRED);
        fileRepository.save(meta);

        try {
            pinataClient.unpinFile(meta.getCid());
            log.info("File [{}] with CID {} unpinned from IPFS", meta.getFilename(), meta.getCid());
        } catch (Exception e) {
            log.error("Failed to unpin file [{}] with CID {} from IPFS", meta.getFilename(), meta.getCid(), e);
        }
    }
}