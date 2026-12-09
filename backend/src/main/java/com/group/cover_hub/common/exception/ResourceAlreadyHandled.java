package com.group.cover_hub.common.exception;

import lombok.Getter;

@Getter
public class ResourceAlreadyHandled extends ResourceConflictException {

    public ResourceAlreadyHandled(String message) {
        super("RESOURCE_ALREADY_HANDLED", message);
    }

    public ResourceAlreadyHandled(String code, String message) {
        super(code, message);
    }
}