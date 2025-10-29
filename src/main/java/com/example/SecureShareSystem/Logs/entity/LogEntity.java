package com.example.SecureShareSystem.Logs.entity;

import com.example.SecureShareSystem.Files.entity.FileStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)  // store as text in DB
    private LogAction action;    // SUCCESS, EXPIRED, BLOCKED

    @Column(name = "file_name")
    private String fileName;       // Can be "-" for failed logins

    private String username;      // Who triggered the action

    @Column(name = "ip_address")
    private String ipAddress;    // For security events

    private String details;     // Additional context

    @Enumerated(EnumType.STRING)
    private LogStatus status;   // "File Uploaded", "File Expired", "Invalid Access Attempt"

    @Column(nullable = false)
    private LocalDateTime timestamp;
}