package com.group.cover_hub.model.dto.response;

import java.util.UUID;

public record ArtistResponse(
        UUID musicBrainzId,
        String name
) {}
