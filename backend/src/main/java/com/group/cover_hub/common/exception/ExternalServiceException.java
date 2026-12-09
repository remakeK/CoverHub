package com.group.cover_hub.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ExternalServiceException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public ExternalServiceException(
            HttpStatus status,
            String code,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.status = status;
        this.code = code;
    }
}