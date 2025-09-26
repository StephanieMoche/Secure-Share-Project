package com.example.SecureShareSystem.Files.repository;


import com.example.SecureShareSystem.Files.entity.FileStatus;
import com.example.SecureShareSystem.Files.entity.Files;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface FileRepository extends JpaRepository<Files, UUID> {

    // Find all files by owner (for lecturer's "My Files" page)
    List<Files> findByOwnerEmail(String ownerEmail);

    // Find active/expired files (for admin overview or cleanup jobs)
    List<Files> findByStatus(FileStatus status);

    // Optional: find files that are near expiry
    @Query("SELECT f FROM Files f WHERE f.expiryDate < :threshold AND f.status = 'ACTIVE'")
    List<Files> findExpiringSoon(@Param("threshold") Instant threshold);

    List<Files> findByExpiryDateBeforeAndStatusNot(Instant now, FileStatus status);

}

