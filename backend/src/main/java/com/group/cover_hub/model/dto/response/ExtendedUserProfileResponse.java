package com.group.cover_hub.model.dto.response;

import java.time.LocalDateTime;

public record ExtendedUserProfileResponse(
    Long id,
    String name,
    String description,
    String avatarUrl,
    LocalDateTime createdAt,
    Long coverCount,
    Long viewCount,
    Long likeCount
) {
}
