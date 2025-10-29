package com.example.SecureShareSystem.Logs.controller.assembler;

import com.example.SecureShareSystem.Logs.controller.dto.LogDto;
import com.example.SecureShareSystem.Logs.entity.LogEntity;
import org.springframework.stereotype.Component;

@Component
public class LogAssembler {
    public LogDto toDto(LogEntity entity) {
        return LogDto.builder()
                .id(entity.getId())
                .action(entity.getAction())
                .fileName(entity.getFileName())
                .username(entity.getUsername())
                .ipAddress(entity.getIpAddress())
                .status(entity.getStatus())
                .details(entity.getDetails())
                .timestamp(entity.getTimestamp())
                .build();
    }

    public LogEntity toEntity(LogDto dto) {
        return LogEntity.builder()
                .id(dto.getId())
                .action(dto.getAction())
                .fileName(dto.getFileName())
                .username(dto.getUsername())
                .ipAddress(dto.getIpAddress())
                .status(dto.getStatus())
                .details(dto.getDetails())
                .timestamp(dto.getTimestamp())
                .build();
    }
}