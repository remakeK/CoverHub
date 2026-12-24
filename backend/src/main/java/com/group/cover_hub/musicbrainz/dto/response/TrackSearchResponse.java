package com.group.cover_hub.musicbrainz.dto.response;

import java.util.List;

public record TrackSearchResponse(
        String title,
        List<ArtistResponse> artists
) {}
