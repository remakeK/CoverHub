package com.group.cover_hub.controller;

import com.group.cover_hub.media.HlsProcessingService;
import com.group.cover_hub.media.StreamService;
import com.group.cover_hub.model.dto.response.HlsFileResponse;
import com.group.cover_hub.model.enums.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.util.Locale;

@RestController
@RequestMapping("/api/covers")
@RequiredArgsConstructor
public class HlsController {
    private final StreamService streamService;

    @GetMapping("/{coverId}/media/hls/{mediaType}/{*objectPath}")
    public ResponseEntity<StreamingResponseBody> getHlsFile(
            @PathVariable Long coverId,
            @PathVariable String mediaType,
            @PathVariable String objectPath
    ) {
        HlsFileResponse file = streamService.streamMedia(
                coverId,
                fromStringToEnum(mediaType),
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

    private MediaType fromStringToEnum(String input) {
        try {
            return MediaType.valueOf(
                    input.toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Указан неподдерживаемый тип медиа"
            );
        }
    }
}