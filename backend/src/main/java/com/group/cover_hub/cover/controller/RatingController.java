package com.group.cover_hub.cover.controller;

import com.group.cover_hub.cover.dto.response.RatingResponse;
import com.group.cover_hub.cover.service.CoverService;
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
public class RatingController {
    private final CoverService coverService;

    @PutMapping("/{coverId}/rating")
    public ResponseEntity<RatingResponse> setRating(
            @PathVariable Long coverId,
            @RequestParam boolean rating
    ) {
        return ResponseEntity.ok(
                coverService.setRating(coverId, rating)
        );
    }

    @DeleteMapping("/{coverId}/rating")
    public ResponseEntity<RatingResponse> deleteRating(
            @PathVariable Long coverId
    ) {
        return ResponseEntity.ok(
                coverService.deleteRating(coverId)
        );
    }
}
