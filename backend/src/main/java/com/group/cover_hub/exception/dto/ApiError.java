package com.group.cover_hub.exception.dto;

public record ApiError(
        String field,
        String code,
        String message
) {
}
