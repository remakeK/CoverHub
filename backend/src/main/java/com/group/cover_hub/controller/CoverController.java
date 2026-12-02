package com.group.cover_hub.controller;

import com.group.cover_hub.model.dto.request.CoverCreateRequest;
import com.group.cover_hub.model.dto.request.CoverRequest;
import com.group.cover_hub.model.dto.response.CoverCreateResponse;
import com.group.cover_hub.model.dto.response.CoverResponse;
import com.group.cover_hub.service.CoverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/covers")
@RequiredArgsConstructor
public class CoverController {
    private final CoverService coverService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CoverCreateResponse> createCover(
            @Valid @RequestBody CoverCreateRequest request
            ){
        CoverCreateResponse response = coverService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
