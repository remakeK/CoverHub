package com.group.cover_hub.cover.dto.response;

import com.group.cover_hub.common.model.enums.CoverStatus;

import java.time.LocalDateTime;

public record CoverCreateResponse(
        Long id,
        String title,
        Long originalTrackId,
        CoverStatus status,
        LocalDateTime createdAt
) {
}
