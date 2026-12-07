package com.group.cover_hub.exception;

import lombok.Getter;

@Getter
public class ResourceConflictException extends RuntimeException {
    private final String code;

    public ResourceConflictException(String message) {
        this("RESOURCE_CONFLICT", message);
    }

    public ResourceConflictException(String code, String message) {
        super(message);
        this.code = code;
    }
}