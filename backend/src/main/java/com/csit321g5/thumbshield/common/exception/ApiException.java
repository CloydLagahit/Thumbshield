package com.csit321g5.thumbshield.common.exception;

import org.springframework.http.HttpStatus;

/** An error we throw on purpose; ApiExceptionHandler turns it into a JSON response with this status. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
