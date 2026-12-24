package com.group.cover_hub.musicbrainz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OriginalTrackRequest(
        @NotBlank
        @Size(max = 255)
        String title,

        @NotEmpty
        List<@NotNull @Valid ArtistResponse> artists
) {
}
