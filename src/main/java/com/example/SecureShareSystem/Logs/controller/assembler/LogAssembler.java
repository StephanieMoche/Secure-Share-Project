package com.example.SecureShareSystem.Logs.controller.assembler;

import com.example.SecureShareSystem.Logs.controller.dto.LogDto;
import com.example.SecureShareSystem.Logs.entity.LogEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class LogAssembler {
    public LogDto toDto(LogEntity entity) {
        return LogDto.builder()
                .action(entity.getAction())
                .fileName(entity.getFileName())
                .email(entity.getEmail())
                .ipAddress(entity.getIpAddress())
                .status(entity.getStatus())
                .details(entity.getDetails())
                .timestamp(entity.getTimestamp())
                .build();
    }

    public LogEntity toEntity(LogDto dto) {
        LogEntity entity = new LogEntity();
        entity.setAction(dto.getAction());
        entity.setFileName(dto.getFileName());
        entity.setStatus(dto.getStatus());
        entity.setEmail(dto.getEmail());
        entity.setIpAddress(dto.getIpAddress());
        entity.setDetails(dto.getDetails());
        entity.setTimestamp(dto.getTimestamp());
        return entity;
    }
}