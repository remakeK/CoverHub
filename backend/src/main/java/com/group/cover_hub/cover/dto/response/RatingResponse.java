package com.group.cover_hub.cover.dto.response;

public record RatingResponse(
        long likes,
        long dislikes,
        Boolean currentUserRating
) {
}
