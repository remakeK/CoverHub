package com.group.cover_hub.common.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {
    private String field;
    private String code;

    public ResourceNotFoundException(String message) {
        this(null, "RESOURCE_NOT_FOUND", message);
    }

    public ResourceNotFoundException(String field, String code, String message){
        super(message);
        this.field = field;
        this.code = code;
    }
}
