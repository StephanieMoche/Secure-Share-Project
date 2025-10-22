package com.example.SecureShareSystem.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<String> handleFileNotFound(FileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(FileExpiredException.class)
    public ResponseEntity<String> handleFileExpired(FileExpiredException ex) {
        return ResponseEntity.status(HttpStatus.GONE).body(ex.getMessage()); // 410 Gone
    }

    @ExceptionHandler(DownloadLimitReachedException.class)
    public ResponseEntity<String> handleDownloadLimit(DownloadLimitReachedException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ex.getMessage()); // 429 message
    }
}
