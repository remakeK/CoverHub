package com.group.cover_hub.model.dto.response;

import java.util.UUID;
import java.util.List;

public record TrackDetailsResponse(
        UUID musicBrainzId,
        String title,
        List<ArtistResponse> artists,
        List<CoverResponse> covers
) {
}
