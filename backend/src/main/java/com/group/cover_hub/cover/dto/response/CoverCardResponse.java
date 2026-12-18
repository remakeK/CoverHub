package com.group.cover_hub.cover.dto.response;

import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;

import java.util.Map;

public record CoverCardResponse(
        Long id,
        String title,
        String authorName,
        String thumbnailUrl,
        String youtubeUrl,
        long likes,
        long dislikes,
        Boolean currentUserRating,
        long views,
        CoverStatus status,
        Map<MediaType, MediaStatus> mediaStatuses
) {}
