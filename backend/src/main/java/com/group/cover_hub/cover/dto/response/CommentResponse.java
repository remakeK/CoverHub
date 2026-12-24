package com.group.cover_hub.cover.dto.response;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long coverId,
        Long userId,
        String text,
        LocalDateTime createdAt
) {}
