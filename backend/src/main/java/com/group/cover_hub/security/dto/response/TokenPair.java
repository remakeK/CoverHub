package com.group.cover_hub.security.dto.response;

public record TokenPair(
        String accessToken,
        String refreshToken
) {
}
