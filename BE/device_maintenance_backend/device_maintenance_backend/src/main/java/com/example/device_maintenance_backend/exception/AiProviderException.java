package com.example.device_maintenance_backend.exception;

import org.springframework.http.HttpStatus;

public class AiProviderException extends RuntimeException {
    private final HttpStatus status;

    // Keep provider exception messages/causes out of the web layer; they can contain request details.
    public AiProviderException(HttpStatus status, String safeMessage) {
        super(safeMessage);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
