package com.group.cover_hub.cover.controller;

import com.group.cover_hub.cover.dto.response.RatingResponse;
import com.group.cover_hub.cover.service.CoverService;
import com.group.cover_hub.cover.service.CoverStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/covers")
@RequiredArgsConstructor
public class CoverStatisticsController {
    private final CoverService coverService;
    private final CoverStatisticsService coverStatisticsService;

    @PutMapping("/{coverId}/rating")
    public ResponseEntity<RatingResponse> setRating(
            @PathVariable Long coverId,
            @RequestParam boolean rating
    ) {
        return ResponseEntity.ok(
                coverStatisticsService.setRating(coverId, rating)
        );
    }

    @DeleteMapping("/{coverId}/rating")
    public ResponseEntity<RatingResponse> deleteRating(
            @PathVariable Long coverId
    ) {
        return ResponseEntity.ok(
                coverStatisticsService.deleteRating(coverId)
        );
    }
}
