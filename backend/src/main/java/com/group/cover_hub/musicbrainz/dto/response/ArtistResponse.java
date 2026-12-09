package com.group.cover_hub.musicbrainz.dto.response;

import java.util.UUID;

public record ArtistResponse(
        UUID musicBrainzId,
        String name
) {}
