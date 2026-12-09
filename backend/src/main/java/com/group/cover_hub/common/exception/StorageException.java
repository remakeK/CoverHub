package com.group.cover_hub.common.exception;

import lombok.Getter;

@Getter
public class StorageException extends RuntimeException {
    private final String code;

    public StorageException(
            String code,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.code = code;
    }
}