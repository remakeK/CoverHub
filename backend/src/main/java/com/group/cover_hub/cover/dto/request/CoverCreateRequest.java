package com.group.cover_hub.cover.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CoverCreateRequest(
        @NotBlank
        @Size(max = 128)
        String title,

        @Size(max = 255)
        String description,

        @NotNull
        @Positive
        Long originalTrackId,

        @NotNull
        @Positive
        Long categoryId,

        String youtubeUrl
) {
}
