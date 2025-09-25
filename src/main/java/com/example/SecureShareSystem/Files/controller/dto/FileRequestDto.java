package com.example.SecureShareSystem.Files.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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

    @NotNull(message = "File must not be null")
    private MultipartFile file;

    @NotNull(message = "Expiry must be provided")
    private Instant expiryDate;

    @Min(value = 60, message = "Minimum expiry duration is 60 seconds (1 minute)")
    private Long durationSeconds;

    /**
     * Max allowed downloads (optional).
     * If not set, file expires only by time.
     */

    @Min(value = 1, message = "Max downloads must be at least 1")
    private Integer maxDownloads;

    @NotBlank(message = "AES metadata must not be blank")
    private String aesMeta; // from frontend encryption step; AES metadata
}
