package com.group.cover_hub.model.dto.response;

import java.util.List;

public record TrackSearchPageResponse(
        List<TrackSearchResponse> content,
        int page,
        int size,
        int totalElements,
        int totalPages
) {
}
