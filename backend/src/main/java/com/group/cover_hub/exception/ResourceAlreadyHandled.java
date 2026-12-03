package com.group.cover_hub.exception;

public class ResourceAlreadyHandled extends IllegalStateException {
    public ResourceAlreadyHandled(String message) {
        super(message);
    }
}
