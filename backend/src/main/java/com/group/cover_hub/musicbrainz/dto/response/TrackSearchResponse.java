package com.group.cover_hub.musicbrainz.dto.response;

import java.util.List;
import java.util.UUID;

public record TrackSearchResponse(
        String title,
        List<ArtistResponse> artists,
        UUID recordingId
) {}
