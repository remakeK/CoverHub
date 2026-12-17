package com.group.cover_hub.musicbrainz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record OriginalTrackRequest(
        @NotBlank
        @Size(max = 255)
        String title,

        @NotNull
        UUID artistMusicBrainzId,

        @NotBlank
        @Size(max = 255)
        String artistName
) {
}
