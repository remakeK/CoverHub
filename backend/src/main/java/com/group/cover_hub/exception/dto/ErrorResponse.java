package com.group.cover_hub.exception.dto;

import java.util.List;

public record ErrorResponse(
        int status,
        List<ApiError> errors
) {
}
