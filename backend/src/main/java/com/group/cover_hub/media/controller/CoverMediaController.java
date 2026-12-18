package com.group.cover_hub.media.controller;

import com.group.cover_hub.media.cover.CoverMediaService;
import com.group.cover_hub.media.cover.CoverProcessingTaskService;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.media.dto.other.MediaDownloadResource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/covers/media")
@RequiredArgsConstructor
public class CoverMediaController {
    private final CoverMediaService coverMediaService;
    private final CoverProcessingTaskService coverProcessingTaskService;

    @GetMapping("/{coverId}/thumbnail")
    public ResponseEntity<StreamingResponseBody> getThumbnail(@PathVariable Long coverId)
            throws IOException {
        InputStream inputStream = coverMediaService.getThumbnail(coverId);

        StreamingResponseBody responseBody = outputStream -> {
            try (inputStream) {
                inputStream.transferTo(outputStream);
            }
        };

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.valueOf("image/webp"))
                .body(responseBody);
    }

    @GetMapping("/{coverId}/{mediaType}/download")
    public ResponseEntity<StreamingResponseBody> downloadMedia(
            @PathVariable Long coverId,
            @PathVariable String mediaType
    ) {
        MediaDownloadResource media = coverMediaService.download(
                coverId,
                MediaType.fromString(mediaType)
        );

        StreamingResponseBody responseBody = outputStream -> {
            try (InputStream inputStream = media.inputStream()) {
                inputStream.transferTo(outputStream);
            }
        };

        return ResponseEntity.ok()
                .contentType(
                        org.springframework.http.MediaType.parseMediaType(
                                media.mimeType()
                        )
                )
                .contentLength(media.fileSize())
                .headers(headers -> headers.setContentDisposition(
                        ContentDisposition.attachment()
                                .filename(media.fileName(), StandardCharsets.UTF_8)
                                .build()
                ))
                .body(responseBody);
    }

    @GetMapping("/{coverId}/{mediaType}/status")
    public ResponseEntity<Map<String, MediaStatus>> getMediaStatus(
            @PathVariable Long coverId,
            @PathVariable String mediaType
    ) {
        MediaStatus mediaStatus = coverMediaService.getMediaStatus(
                coverId,
                MediaType.fromString(mediaType)
        );

        return ResponseEntity.ok(
                Map.of("status", mediaStatus)
        );
    }

    @PostMapping("/{coverId}/{mediaType}/process")
    public ResponseEntity<String> processMedia(
            @PathVariable Long coverId,
            @PathVariable String mediaType
    ) {
        coverProcessingTaskService.startProcessing(
                coverId,
                MediaType.fromString(mediaType)
        );

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body("Задача обработки принята");
    }


    @PostMapping("/{coverId}/all")
    public ResponseEntity<String> uploadAllMedia(
            @PathVariable Long coverId,
            @RequestParam(required = false) MultipartFile video,
            @RequestParam(required = false) MultipartFile audio,
            @RequestParam(required = false) MultipartFile image
    ) {
        uploadIfPresent(coverId, video, MediaType.VIDEO);
        uploadIfPresent(coverId, audio, MediaType.AUDIO);
        uploadIfPresent(coverId, image, MediaType.IMAGE);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Все файлы загрузились без ошибок.");
    }

    @PutMapping("/{coverId}/youtube")
    public ResponseEntity<String> setYoutube(
            @PathVariable Long coverId,
            @RequestParam String youtubeUrl
    ) {
        coverMediaService.setYoutube(coverId, youtubeUrl);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Ссылка на ютуб успешно обновлена");
    }

    @DeleteMapping("/{coverId}/youtube")
    public ResponseEntity<Void> removeYoutube(@PathVariable Long coverId) {
        coverMediaService.deleteYoutube(coverId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{coverId}/{mediaType}")
    public ResponseEntity<Void> deleteMedia(
            @PathVariable Long coverId,
            @PathVariable String mediaType
    ) {
        coverMediaService.delete(coverId, MediaType.fromString(mediaType));

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{coverId}/{mediaType}")
    public ResponseEntity<String> uploadMedia(
            @PathVariable Long coverId,
            @PathVariable String mediaType,
            @RequestParam MultipartFile file
    ) {
        coverMediaService.upload(coverId, file, MediaType.fromString(mediaType));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Файл успешно загружен.");
    }

    private void uploadIfPresent(Long coverId, MultipartFile file, MediaType mediaType) {
        if (file != null && !file.isEmpty()) {
            coverMediaService.upload(coverId, file, mediaType);
        }
    }

}
