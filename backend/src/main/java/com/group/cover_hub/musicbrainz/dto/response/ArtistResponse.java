package com.group.cover_hub.musicbrainz.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record ArtistResponse(
        @NotNull UUID musicBrainzId,
        @NotBlank @Size(max = 255) String name
) {}
