package com.group.cover_hub.model.dto.response;

import com.group.cover_hub.model.enums.UserRole;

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
