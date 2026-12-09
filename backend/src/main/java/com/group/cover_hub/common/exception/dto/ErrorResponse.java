package com.group.cover_hub.common.exception.dto;

import java.util.List;

public record ErrorResponse(
        int status,
        List<ApiError> errors
) {
}
