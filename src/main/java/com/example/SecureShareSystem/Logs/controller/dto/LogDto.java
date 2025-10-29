package com.example.SecureShareSystem.Logs.controller.dto;

import com.example.SecureShareSystem.Logs.entity.LogAction;
import com.example.SecureShareSystem.Logs.entity.LogStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogDto {
    private UUID id;
    private LogAction action;
    private String fileName;
    private String username;
    private LogStatus status;
    private String details;
    private String ipAddress;
    private LocalDateTime timestamp;
}
