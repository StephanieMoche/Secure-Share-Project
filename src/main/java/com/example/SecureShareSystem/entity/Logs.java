package com.example.SecureShareSystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name = "logs")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class Logs {

    @Id
    @GeneratedValue
    private UUID id;

    private int userId; //confirm the type

    private String action; //action (UPLOAD/DOWNLOAD/EXPIRE/FAILED_ACCESS)

    @Column(nullable = false)
    private String email;


    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;

}
