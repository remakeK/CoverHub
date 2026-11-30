package com.group.cover_hub.model.dto.response;

import java.io.InputStream;

public record HlsFileResponse(
        InputStream inputStream,
        String contentType
) {
}