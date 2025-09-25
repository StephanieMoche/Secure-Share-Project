package com.example.SecureShareSystem.Files.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class FileRequestDto {

    @NotNull
    private MultipartFile file;

    @NotNull
    private Instant expiryDate;

    @Min(1)
    private Integer maxDownloads;

    private String aesMeta; // from frontend encryption step; AES metadata
}
