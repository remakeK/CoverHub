package com.group.cover_hub.cover.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CoverCategoryUpdateRequest(
        @NotNull
        @Positive
        Long categoryId
) {
}
