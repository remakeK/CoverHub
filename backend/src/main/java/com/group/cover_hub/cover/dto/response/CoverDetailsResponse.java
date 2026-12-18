package com.group.cover_hub.cover.dto.response;

import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.cover.enums.CategoryTitle;

import java.util.Map;

public record CoverDetailsResponse(
        Long id,
        String title,
        String description,
        Long authorId,
        String authorName,
        String thumbnailUrl,
        long likes,
        long dislikes,
        Boolean currentUserRating,
        long views,
        CategoryTitle category,
        Long originalTrackId,
        String originalTrackTitle,
        String originalArtistName,
        String youtubeUrl,
        CoverStatus status,
        Map<MediaType, MediaStatus> mediaStatuses
) {
}
