package com.group.cover_hub.musicbrainz.dto.response;

import com.group.cover_hub.model.dto.response.ArtistResponse;

public record TrackSearchResponse(
        String title,
        ArtistResponse artist
) {}
