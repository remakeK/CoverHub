package com.group.cover_hub.musicbrainz.controller;

import com.group.cover_hub.model.dto.response.PageResponse;
import com.group.cover_hub.model.dto.response.TrackSearchResponse;
import com.group.cover_hub.musicbrainz.service.TrackSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracks")
@RequiredArgsConstructor
public class TrackController {
    private final TrackSearchService trackSearchService;

    @GetMapping("/search")
    public PageResponse<TrackSearchResponse> search(
            @RequestParam String title,
            @RequestParam String artist,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return trackSearchService.search(
                title, artist, page, size
        );
    }
}