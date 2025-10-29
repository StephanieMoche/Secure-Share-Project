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
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FilesServiceImpl implements FilesService {

    private final FileRepository fileRepository;
    private final FileAssembler fileAssembler;
    private final IpfsClient ipfsClient;
    private final MailService mailService;


    @Override
    @Transactional
    public UUID uploadFile(String ownerEmail, FileRequestDto request) throws IOException, java.io.IOException {
        log.info("Uploading file for owner: {}", ownerEmail);

        // Upload encrypted file to IPFS
        String cid = ipfsClient.uploadFile(request.getFile());

        // Convert DTO → Entity
        Files file = fileAssembler.toEntity(ownerEmail, cid, request);

        // Save to DB
        fileRepository.save(file);
        log.info("File [{}] uploaded successfully with CID [{}]", file.getFilename(), file.getCid());

        // Send confirmation email
        mailService.sendFileUploadNotification(file);

        return file.getId();
    }


    @Override
    @Transactional
    public FileDownloadResponse downloadFile(UUID id) throws IOException, FileNotFoundException {
        Files file = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File with ID " + id + " not found"));

        //  Expiry check
        if (file.getExpiryDate() != null && file.getExpiryDate().isBefore(Instant.now())) {
            handleFileExpiry(file);
            throw new FileExpiredException("File has expired");
        }

        // Check duration rule
        if (file.getDurationMinutes() != null) {
            Instant expiryFromDuration = file.getCreatedAt().plus(Duration.ofMinutes(file.getDurationMinutes()));
            if (expiryFromDuration.isBefore(Instant.now())) {
                handleFileExpiry(file);
                throw new IllegalStateException("This file has expired.");
            }
        }

        //  Download limit check
        if (file.getMaxDownloads() != null && file.getDownloadCount() >= file.getMaxDownloads()) {
            handleFileExpiry(file);
            throw new DownloadLimitReachedException("Download limit reached");
        }

        //  Fetch file bytes from IPFS
        byte[] content = ipfsClient.fetchFile(file.getCid());

        //  Increment count
        file.setDownloadCount(file.getDownloadCount() + 1);
        fileRepository.save(file);

        log.info("File [{}] downloaded successfully. New count = {}", file.getFilename(), file.getDownloadCount());

        // Notify uploader
        mailService.sendFileDownloadNotification(file);

        // Return metadata (frontend handles encrypted data separately)
        return fileAssembler.toDownloadResponse(file, content);
    }


    @Override
    @Transactional
    public byte[] getFileContent(UUID id) throws IOException, FileNotFoundException {
        Files file = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File with ID " + id + " not found"));

        if (file.getExpiryDate() != null && file.getExpiryDate().isBefore(Instant.now())) {
            handleFileExpiry(file);
            throw new FileExpiredException("File has expired");
        }

        if (file.getMaxDownloads() != null && file.getDownloadCount() >= file.getMaxDownloads()) {
            handleFileExpiry(file);
            throw new DownloadLimitReachedException("Download limit reached");
        }

        byte[] content = ipfsClient.fetchFile(file.getCid());

        file.setDownloadCount(file.getDownloadCount() + 1);
        fileRepository.save(file);

        log.info("File [{}] content retrieved. Download count now = {}", file.getFilename(), file.getDownloadCount());

        mailService.sendFileDownloadNotification(file);
        return content;
    }


    @Override
    public FileMetaResponse getFileMeta(UUID id) throws FileNotFoundException {
        Files file = fileRepository.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File with ID " + id + " not found"));
        return fileAssembler.toMetaResponse(file);
    }

    @Override
    public List<FileMetaResponse> getFilesByOwner(String ownerEmail) {
        return fileRepository.findByOwnerEmail(ownerEmail).stream()
                .map(fileAssembler::toMetaResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FileMetaResponse> getAllFiles() {
        return fileRepository.findAll().stream()
                .map(fileAssembler::toMetaResponse)
                .collect(Collectors.toList());
    }


    @Override
    public List<Files> findExpiredFiles() {
        Instant now = Instant.now();
        return fileRepository.findByExpiryDateBeforeAndStatusNot(now, FileStatus.EXPIRED);
    }

    @Override
    @Transactional
    public void handleFileExpiry(Files file) {
        if (file.getStatus() == FileStatus.EXPIRED) return;

        try {
            ipfsClient.unpinFile(file.getCid());
            ipfsClient.garbageCollect(); // optional
        } catch (Exception e) {
            log.warn("Failed to unpin IPFS file [{}]: {}", file.getCid(), e.getMessage());
        }

        file.setStatus(FileStatus.EXPIRED);
        fileRepository.save(file);

        mailService.sendFileExpiryNotification(file);
        log.info("File [{}] marked as expired.", file.getFilename());
    }
}