package com.example.SecureShareSystem.Logs.repository;

import com.example.SecureShareSystem.Logs.entity.LogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LogRepository extends JpaRepository<LogEntity, UUID> {
    List<LogEntity> findByUsernameOrderByTimestampDesc(String username);
    List<LogEntity> findAllByOrderByTimestampDesc();
}