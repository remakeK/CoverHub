package com.group.cover_hub.media.controller;

import com.group.cover_hub.media.service.StreamService;
import com.group.cover_hub.model.dto.response.HlsFileResponse;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.security.service.CoverAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;

@RestController
@RequestMapping("/api/covers/media")
@RequiredArgsConstructor
public class HlsController {
    private final StreamService streamService;
    private final CoverAccessService coverAccessService;

    @GetMapping("/{coverId}/hls/{mediaType}/{*objectPath}")
    public ResponseEntity<StreamingResponseBody> getHlsFile(
            @PathVariable Long coverId,
            @PathVariable String mediaType,
            @PathVariable String objectPath
    ) {
        HlsFileResponse file = streamService.streamMedia(
                coverId,
                MediaType.fromString(mediaType),
                objectPath
        );

        StreamingResponseBody responseBody = outputStream -> {
            try (InputStream inputStream = file.inputStream()) {
                inputStream.transferTo(outputStream);
            }
        };

        return ResponseEntity.ok()
                .contentType(
                        org.springframework.http.MediaType.parseMediaType(
                                file.contentType()
                        )
                )
                .cacheControl(CacheControl.noCache())
                .body(responseBody);
    }
}