package com.example.SecureShareSystem.exception;

public class DownloadLimitReachedException extends RuntimeException {
    public DownloadLimitReachedException(String message) {
        super(message);
    }
}
