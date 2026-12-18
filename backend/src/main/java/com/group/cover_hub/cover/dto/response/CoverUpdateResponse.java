package com.group.cover_hub.cover.dto.response;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CoverUpdateResponse(
        Long coverId,
        String title,
        String description,
        Long categoryId,
        Long originalTrackId
){
}
