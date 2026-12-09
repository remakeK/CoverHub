package com.group.cover_hub.media.cover;

import com.group.cover_hub.common.exception.InvalidArgumentException;
import com.group.cover_hub.media.infrastructure.MinioStorageService;
import com.group.cover_hub.media.util.MediaObjectKeys;
import com.group.cover_hub.media.dto.response.HlsFileResponse;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.security.service.CoverAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class HlsStreamService {

    private final CoverAccessService coverAccessService;
    private final MinioStorageService minioStorageService;

    public HlsFileResponse streamMedia(
            Long coverId,
            MediaType mediaType,
            String objectPath
    ) {
        if (mediaType != MediaType.AUDIO
                && mediaType != MediaType.VIDEO) {

            throw new InvalidArgumentException(
                    "mediaType",
                    "INVALID_HLS_MEDIA_TYPE",
                    "Неподдерживаемый тип медиа для HLS"
            );
        }

        coverAccessService.checkReadAccess(coverId);

        String relativePath = validatePath(objectPath);

        String objectKey =
                MediaObjectKeys.hlsPrefix(coverId, mediaType)
                        + relativePath;

        String contentType = getContentType(relativePath);

        InputStream inputStream =
                minioStorageService.downloadObject(objectKey);

        return new HlsFileResponse(
                inputStream,
                contentType
        );
    }

    private String validatePath(String objectPath) {
        if (objectPath == null || objectPath.isBlank()) {
            throw invalidPath();
        }

        String relativePath = objectPath.startsWith("/")
                ? objectPath.substring(1)
                : objectPath;

        if (relativePath.isBlank()
                || relativePath.contains("\\")) {
            throw invalidPath();
        }

        for (String part : relativePath.split("/", -1)) {
            if (part.isEmpty()
                    || part.equals(".")
                    || part.equals("..")) {

                throw invalidPath();
            }
        }

        return relativePath;
    }

    private InvalidArgumentException invalidPath() {
        return new InvalidArgumentException(
                "objectPath",
                "INVALID_HLS_PATH",
                "Некорректный путь к HLS-файлу"
        );
    }

    private String getContentType(String path) {
        String name = path.toLowerCase(Locale.ROOT);

        if (name.endsWith(".m3u8")) {
            return "application/vnd.apple.mpegurl";
        }

        if (name.endsWith(".ts")) {
            return "video/mp2t";
        }

        throw new InvalidArgumentException(
                "objectPath",
                "INVALID_HLS_FILE_TYPE",
                "Неподдерживаемый тип HLS-файла"
        );
    }
}