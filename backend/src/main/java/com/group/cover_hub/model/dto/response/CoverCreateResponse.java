package com.group.cover_hub.model.dto.response;

import com.group.cover_hub.model.enums.CoverStatus;

public record CoverCreateResponse(
        Long id,
        String title,
        Long originalTrackId,
        CoverStatus status
) {
}
