package com.group.cover_hub.common.exception.dto;

public record ApiError(
        String field,
        String code,
        String message
) {
}
