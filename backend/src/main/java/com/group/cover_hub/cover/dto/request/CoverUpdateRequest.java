package com.group.cover_hub.cover.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CoverUpdateRequest(
        @Size(min = 1, max = 128)
        String title,

        @Size(max = 255)
        String description,

        @Positive
        Long categoryId,

        @Positive
        Long originalTrackId
) {
}
