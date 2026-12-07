package com.group.cover_hub.model.dto.response;

import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.model.enums.MediaType;

import java.util.Map;

public record MyCoverResponse(
        Long id,
        String title,
        String thumbnailUrl,
        CoverStatus status,
        Map<MediaType, MediaStatus> mediaStatuses
) {
}
