package com.example.SecureShareSystem.Files.service;

import com.example.SecureShareSystem.Files.controller.assembler.FileAssembler;
import com.example.SecureShareSystem.Files.controller.dto.FileDownloadResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileMetaResponse;
import com.example.SecureShareSystem.Files.controller.dto.FileRequestDto;
import com.example.SecureShareSystem.Files.entity.FileStatus;
import com.example.SecureShareSystem.Files.entity.Files;
import com.example.SecureShareSystem.Files.repository.FileRepository;
import com.example.SecureShareSystem.exception.DownloadLimitReachedException;
import com.example.SecureShareSystem.exception.FileExpiredException;
import com.example.SecureShareSystem.ipfs.IpfsClient;
import io.jsonwebtoken.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilesServiceImpl implements FilesService {

    private final FileRepository fileRepository;
    private final IpfsClient ipfsClient;   // local IPFS client
    private final FileAssembler assembler; // maps entity -> DTO
    private final MailService mailService; // sends notifications

    @Override
    public UUID uploadFile(String ownerEmail, FileRequestDto request) throws IOException, java.io.IOException {
        // Upload encrypted file to IPFS
        String cid = ipfsClient.uploadFile(request.getFile());

        Files record = new Files()
                .setId(UUID.randomUUID())
                .setOwnerEmail(ownerEmail)
                .setFilename(request.getFile().getOriginalFilename())
                .setSizeBytes(request.getFile().getSize())
                .setCid(cid)
                .setAesMeta(request.getAesMeta())
                .setMaxDownloads(request.getMaxDownloads())
                .setExpiryDate(request.getExpiryDate())
                .setDownloadCount(0)
                .setStatus(FileStatus.ACTIVE)
                .setCreatedAt(Instant.now());

        fileRepository.save(record);
        log.info("File [{}] uploaded successfully by {} with CID {}", record.getFilename(), ownerEmail, cid);

        // Notify admin/lecturer
        mailService.sendFileUploadNotification(record);

        return record.getId();
    }

    @Override
    @Transactional
    public FileDownloadResponse downloadFile(UUID id) throws FileNotFoundException {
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

        // Fetch from IPFS
        byte[] content;
        try {
            content = ipfsClient.fetchFile(meta.getCid());
        } catch (IOException e) {
            log.error("Error fetching file [{}] with CID {}", meta.getFilename(), meta.getCid(), e);
            throw e;
        }

        // Update download count AFTER successful fetch
        meta.setDownloadCount(meta.getDownloadCount() + 1);
        fileRepository.save(meta);
        log.info("File [{}] downloaded successfully. Download count = {}", meta.getFilename(), meta.getDownloadCount());

        // Notify admin/lecturer
        mailService.sendFileDownloadNotification(meta);

        return assembler.toDownloadResponse(meta, content);
    }

    @Override
    public FileMetaResponse getFileMeta(UUID id) throws FileNotFoundException {
        Files record = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File with ID " + id + " not found"));

        return assembler.toMetaResponse(record);
    }

    @Override
    public List<FileMetaResponse> getFilesByOwner(String ownerEmail) {
        return fileRepository.findByOwnerEmail(ownerEmail).stream()
                .map(assembler::toMetaResponse)
                .toList();
    }

    @Override
    public List<FileMetaResponse> getAllFiles() {
        return fileRepository.findAll().stream()
                .map(assembler::toMetaResponse)
                .toList();
    }

    @Override
    public List<Files> findExpiredFiles() {
        Instant now = Instant.now();
        return fileRepository.findByExpiryDateBeforeAndStatusNot(now, FileStatus.EXPIRED);
    }

    /**
     * Handle file expiry/cleanup (set status EXPIRED + unpin + notify).
     * We keep record in DB for audit purposes (no delete).
     */
    public void handleFileExpiry(Files meta) {
        meta.setStatus(FileStatus.EXPIRED);
        fileRepository.save(meta);

        try {
            ipfsClient.unpinFile(meta.getCid());
            ipfsClient.garbageCollect(); // fully remove from node

            log.info("File [{}] with CID {} fully removed from IPFS", meta.getFilename(), meta.getCid());

            // Notify admin/lecturer
            mailService.sendFileExpiryNotification(meta);
        } catch (Exception e) {
            log.error("Failed to unpin file [{}] with CID {} from IPFS", meta.getFilename(), meta.getCid(), e);
        }
    }
}
