package com.group.cover_hub.cover.dto.request;

import com.group.cover_hub.cover.enums.CoverPeriod;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.cover.enums.RatingFilterRequest;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record CoverFilterRequest(
        String query,
        Set<MediaType> mediaTypes,
        Set<Long> categoryIds,
        @Positive
        Long originalTrackId,
        CoverPeriod coverPeriod,
        RatingFilterRequest ratingFilterRequest
) {
}
