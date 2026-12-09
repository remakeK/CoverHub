package com.group.cover_hub.common.exception;

import lombok.Getter;

@Getter
public class InvalidArgumentException extends RuntimeException {

    private final String field;
    private final String code;

    public InvalidArgumentException(
            String field,
            String code,
            String message
    ) {
        super(message);
        this.field = field;
        this.code = code;
    }
}