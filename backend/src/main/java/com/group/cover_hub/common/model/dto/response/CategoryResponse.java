package com.group.cover_hub.common.model.dto.response;

import com.group.cover_hub.common.model.enums.CategoryTitle;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CategoryResponse(
        @NotNull(message = "Id категории обязателен")
        @Positive
        Long categoryId,
        CategoryTitle categoryTitle
) {
}