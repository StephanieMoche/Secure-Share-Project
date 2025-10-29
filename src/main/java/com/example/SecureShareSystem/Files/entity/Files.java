package com.example.SecureShareSystem.Files.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;
@Data
@Entity
@Table(name = "files")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class Files {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "owner_email", nullable = false)
    private String ownerEmail;

    @Column(nullable = false)
    private String cid; // IPFS CID

    @Column(nullable = false)
    private String filename;

    @Column(name = "size_bytes")
    private long sizeBytes;

    @Column(name = "expiry_date")
    private Instant expiryDate;

    @Column(name = "max_downloads")
    private Integer maxDownloads;

    @Column(name = "download_count")
    private Integer downloadCount = 0;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)  // store as text in DB
    private FileStatus status = FileStatus.ACTIVE;

    @Column(name = "aes_meta", columnDefinition = "TEXT")
    private String aesMeta; // JSON string: { iv, alg }

    @Column(name = "expiry_reason")
    private String expiryReason;


    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}


