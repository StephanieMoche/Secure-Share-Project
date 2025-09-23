package com.example.SecureShareSystem.Files.repository;


import com.example.SecureShareSystem.Files.entity.Files;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FileRepository extends JpaRepository<Files, UUID> {
}
