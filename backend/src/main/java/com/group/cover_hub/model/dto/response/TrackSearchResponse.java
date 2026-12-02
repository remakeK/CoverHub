package com.group.cover_hub.model.dto.response;

import java.util.List;
import java.util.UUID;

public record TrackSearchResponse(
        String title,
        ArtistResponse artist
) {}
