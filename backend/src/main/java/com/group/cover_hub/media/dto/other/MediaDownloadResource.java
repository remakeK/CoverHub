package com.group.cover_hub.media.dto.other;

import java.io.InputStream;

public record MediaDownloadResource(
        InputStream inputStream,
        String fileName,
        String mimeType,
        long fileSize
) {
}
