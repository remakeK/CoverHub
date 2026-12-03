package com.group.cover_hub.controller;

import com.group.cover_hub.model.dto.request.CoverCreateRequest;
import com.group.cover_hub.model.dto.response.CoverCreateResponse;
import com.group.cover_hub.service.CoverService;
import com.group.cover_hub.service.CoverStatusService;
import io.minio.errors.MinioException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/covers")
@RequiredArgsConstructor
public class CoverController {
    private final CoverService coverService;
    private final CoverStatusService coverStatusService;

    @PostMapping("/draft")
    public ResponseEntity<CoverCreateResponse> createCover(
            @Valid @RequestBody CoverCreateRequest request
            ){
        CoverCreateResponse response = coverService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{coverId}/publish")
    public ResponseEntity<String> publishCover(@PathVariable Long coverId){
        coverStatusService.publishCover(coverId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Кавер успешно опубликован.");
    }

    @DeleteMapping("/{coverId}")
    public ResponseEntity<Void> delete(@PathVariable Long coverId){
        try {
            coverService.delete(coverId);
        } catch (MinioException | IOException e) {
            throw new RuntimeException(
                    "Ошибка при удалении кавера"
            );
        }

        return ResponseEntity.noContent().build();
    }
}
