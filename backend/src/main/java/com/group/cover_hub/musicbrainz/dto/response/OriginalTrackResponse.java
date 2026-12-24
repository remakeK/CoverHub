package com.group.cover_hub.musicbrainz.dto.response;

import com.group.cover_hub.common.model.enums.OriginalTrackStatus;
import java.util.List;

public record OriginalTrackResponse(
        Long id,
        String title,
        String description,
        List<ArtistResponse> artists,
        OriginalTrackStatus status
){}
