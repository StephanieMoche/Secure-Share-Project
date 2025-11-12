package com.example.SecureShareSystem.Logs.controller;

import com.example.SecureShareSystem.Logs.controller.dto.LogDto;
import com.example.SecureShareSystem.Logs.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @GetMapping
    public ResponseEntity<List<LogDto>> getAllLogs() {
        return ResponseEntity.ok(logService.getAllLogs());
    }

    @GetMapping("/user/{email}")
    public ResponseEntity<List<LogDto>> getUserLogs(@PathVariable String email) {
        return ResponseEntity.ok(logService.getLogsByUser(email));
    }

    @PostMapping
    public ResponseEntity<LogDto> createLog(@RequestBody LogDto logDto) {
        return ResponseEntity.ok(logService.saveLog(logDto));
    }
}
