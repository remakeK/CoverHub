package com.group.cover_hub.user.dto.response;

import com.group.cover_hub.common.model.enums.UserRole;

import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String name,
        String email,
        String description,
        UserRole role,
        LocalDateTime createdAt
) {
}
