package com.group.cover_hub.musicbrainz.dto.other;

import java.util.UUID;

public record TrackKey(
        UUID artistId,
        String normalizedTitle
) {}