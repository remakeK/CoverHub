package com.group.cover_hub.common.exception;

import lombok.Getter;

@Getter
public class ResourceAlreadyExistsException extends RuntimeException {
    private final String field;
    private final String code;

    public ResourceAlreadyExistsException(String message) {
        this(null, "RESOURCE_ALREADY_EXISTS", message);
    }

    public ResourceAlreadyExistsException(String field, String code, String message){
        super(message);
        this.field = field;
        this.code = code;
    }
}