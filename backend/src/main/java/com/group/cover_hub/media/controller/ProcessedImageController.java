package com.group.cover_hub.media.controller;

import com.group.cover_hub.media.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/covers/media")
@RequiredArgsConstructor
public class ProcessedImageController {
    private final MediaService mediaService;

    @GetMapping("/{coverId}/thumbnail")
    public ResponseEntity<StreamingResponseBody> getThumbnail(@PathVariable Long coverId) throws IOException {
        InputStream inputStream = mediaService.getThumbnail(coverId);

        StreamingResponseBody responseBody = outputStream -> {
            try (inputStream) {
                inputStream.transferTo(outputStream);
            }
        };

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.valueOf("image/webp"))
                .body(responseBody);
    }
}
