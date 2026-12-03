package com.group.cover_hub.musicbrainz.dto.response;

import com.group.cover_hub.model.dto.response.ArtistResponse;
import com.group.cover_hub.model.enums.OriginalTrackStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

public record OriginalTrackResponse(
        Long id,
        String title,
        ArtistResponse artist,
        OriginalTrackStatus status
){}