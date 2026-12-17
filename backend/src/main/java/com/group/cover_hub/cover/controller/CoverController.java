package com.group.cover_hub.cover.controller;

import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.cover.dto.request.CoverCreateRequest;
import com.group.cover_hub.cover.dto.request.CoverCategoryUpdateRequest;
import com.group.cover_hub.cover.dto.request.CoverFilterRequest;
import com.group.cover_hub.cover.dto.response.CoverCreateResponse;
import com.group.cover_hub.cover.dto.response.CoverCardResponse;
import com.group.cover_hub.cover.dto.response.CoverDetailsResponse;
import com.group.cover_hub.cover.dto.response.MyCoverResponse;
import com.group.cover_hub.cover.enums.CoverSortType;
import com.group.cover_hub.cover.service.CoverCreateDeleteService;
import com.group.cover_hub.cover.service.CoverSearchService;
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
    private final CoverCreateDeleteService coverCreateDeleteService;
    private final CoverStatusService coverStatusService;
    private final CoverSearchService coverSearchService;

    @GetMapping("/me")
    public List<MyCoverResponse> getMyCovers() {
        return coverService.getMyCovers();
    }

    @GetMapping("/user/{userId}")
    public PageResponse<CoverCardResponse> getCoversByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return coverService.getPublishedCovers(userId, page, size);
    }

    @GetMapping("/{coverId}")
    public CoverDetailsResponse getCover(
            @PathVariable Long coverId
    ) {
        return coverService.getPublishedCover(coverId);
    }

    @PostMapping("/{coverId}")
    public long addView(@PathVariable Long coverId){
        return coverService.increaseView(coverId);
    }

    @PostMapping("/draft")
    public ResponseEntity<CoverCreateResponse> createCover(
            @Valid @RequestBody CoverCreateRequest request
    ) {
        CoverCreateResponse response = coverCreateDeleteService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public PageResponse<CoverCardResponse> getCovers(
            @Valid @ModelAttribute CoverFilterRequest filter,
            @RequestParam(defaultValue = "POPULAR") CoverSortType sortType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size
            ){
        return coverSearchService.search(filter, sortType, page, size);
    }


    @PostMapping("/{coverId}/publish")
    public ResponseEntity<String> publishCover(
            @PathVariable Long coverId
    ) {
        coverStatusService.publishCover(coverId);

        return ResponseEntity
                .ok("Кавер успешно опубликован.");
    }

    @PatchMapping("/{coverId}/category")
    public ResponseEntity<Void> updateCategory(
            @PathVariable Long coverId,
            @Valid @RequestBody CoverCategoryUpdateRequest request
    ) {
        coverService.updateCategory(coverId, request.categoryId());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{coverId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long coverId
    ) {
        coverCreateDeleteService.delete(coverId);

        return ResponseEntity.noContent().build();
    }
}
