package com.example.SecureShareSystem.Logs.service;

import com.example.SecureShareSystem.Logs.controller.dto.LogDto;
import com.example.SecureShareSystem.Logs.entity.LogAction;
import com.example.SecureShareSystem.Logs.entity.LogStatus;

import java.util.List;

public interface LogService {
    List<LogDto> getAllLogs();               // Admin view

    List<LogDto> getLogsByUser(String username); // Lecturer view

    LogDto saveLog(LogDto logDto);           // Record a new event
}
