package com.group.cover_hub.musicbrainz.controller;

import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.musicbrainz.dto.response.TrackSearchResponse;
import com.group.cover_hub.musicbrainz.dto.request.OriginalTrackRequest;
import com.group.cover_hub.musicbrainz.dto.response.OriginalTrackResponse;
import com.group.cover_hub.musicbrainz.service.OriginalTrackService;
import com.group.cover_hub.musicbrainz.service.TrackSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracks")
@RequiredArgsConstructor
public class TrackController {
    private final TrackSearchService trackSearchService;
    private final OriginalTrackService originalTrackService;

    @GetMapping("/search")
    public PageResponse<TrackSearchResponse> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return trackSearchService.search(
                query, page, size
        );
    }

    @PostMapping("/info")
    public OriginalTrackResponse getTrackInfo(
            @Valid @RequestBody OriginalTrackRequest request
    ){
        return originalTrackService.getTrackInfo(request);
    }

    @GetMapping("/{trackId}")
    public OriginalTrackResponse getTrackById(
            @PathVariable Long trackId
    ) {
        return originalTrackService.getById(trackId);
    }
}
