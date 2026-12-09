package com.group.cover_hub.cover.controller;

import com.group.cover_hub.cover.dto.request.CoverCreateRequest;
import com.group.cover_hub.cover.dto.response.CoverCreateResponse;
import com.group.cover_hub.cover.dto.response.MyCoverResponse;
import com.group.cover_hub.cover.service.CoverService;
import com.group.cover_hub.cover.service.CoverStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/covers")
@RequiredArgsConstructor
public class CoverController {
    private final CoverService coverService;
    private final CoverStatusService coverStatusService;

    @GetMapping("/me")
    public List<MyCoverResponse> getMyCovers(){
        return coverService.getMyCovers();
    }

    @PostMapping("/draft")
    public ResponseEntity<CoverCreateResponse> createCover(
            @Valid @RequestBody CoverCreateRequest request
    ) {
        CoverCreateResponse response = coverService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{coverId}/publish")
    public ResponseEntity<String> publishCover(
            @PathVariable Long coverId
    ) {
        coverStatusService.publishCover(coverId);

        return ResponseEntity
                .ok("Кавер успешно опубликован.");
    }

    @DeleteMapping("/{coverId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long coverId
    ) {
        coverService.delete(coverId);

        return ResponseEntity.noContent().build();
    }
}