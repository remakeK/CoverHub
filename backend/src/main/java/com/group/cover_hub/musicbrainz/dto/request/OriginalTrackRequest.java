package com.group.cover_hub.musicbrainz.dto.request;

import java.util.UUID;

public record OriginalTrackRequest(
        String title,
        UUID artistMusicBrainzId,
        String artistName
) {
}
