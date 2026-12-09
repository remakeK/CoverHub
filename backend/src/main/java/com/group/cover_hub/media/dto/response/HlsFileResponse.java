package com.group.cover_hub.media.dto.response;

import java.io.InputStream;

public record HlsFileResponse(
        InputStream inputStream,
        String contentType
) {
}