package com.example.SecureShareSystem.Logs.service;

import com.example.SecureShareSystem.Logs.controller.assembler.LogAssembler;
import com.example.SecureShareSystem.Logs.controller.dto.LogDto;
import com.example.SecureShareSystem.Logs.entity.LogEntity;
import com.example.SecureShareSystem.Logs.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final LogRepository logRepository;
    private final LogAssembler logAssembler;

    @Override
    public List<LogDto> getAllLogs() {
        return logRepository.findAllByOrderByTimestampDesc()
                .stream()
                .map(logAssembler::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LogDto> getLogsByUser(String username) {
        return logRepository.findByUsernameOrderByTimestampDesc(username)
                .stream()
                .map(logAssembler::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public LogDto saveLog(LogDto dto) {
        LogEntity entity = logAssembler.toEntity(dto);
        if (entity.getTimestamp() == null) {
            entity.setTimestamp(LocalDateTime.now());
        }
        return logAssembler.toDto(logRepository.save(entity));
    }
}
