package com.group.cover_hub.musicbrainz.dto.response;

public record TrackSearchResponse(
        String title,
        ArtistResponse artist
) {}
