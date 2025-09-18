package com.example.SecureShareSystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigInteger;
import java.time.Instant;
import java.util.UUID;
@Data
@Entity
@Table(name = "Files")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class Files {

    @Id
    @GeneratedValue
    private UUID id;

    private BigInteger cid; //confirm this

    private BigInteger ownerId; //confirm this

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String size; // confirm the type

    @Column(nullable = false)
    private String expiry; // confirm the type

    @Column(name = "max_downloads")
    private String maxDownloads; // confirm this

    @Column(name = "download_count")
    private Integer downloadCount;

    @Column
    private String status;

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
}


