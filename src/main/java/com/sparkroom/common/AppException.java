package com.sparkroom.common;

import org.springframework.http.HttpStatus;

/**
 * Base application exception carrying an HTTP status code for clean API error mapping.
 */
public class AppException extends RuntimeException {

    private final HttpStatus status;

    public AppException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
