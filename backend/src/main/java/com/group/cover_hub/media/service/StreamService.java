package com.group.cover_hub.media.service;

import com.group.cover_hub.model.dto.response.HlsFileResponse;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.security.service.CoverAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class StreamService {
    private final CoverAccessService coverAccessService;
    private final MinioStorageService minioStorageService;

    public HlsFileResponse streamMedia(
            Long coverId,
            MediaType mediaType,
            String objectPath
    ) {
        if (mediaType != MediaType.AUDIO
                && mediaType != MediaType.VIDEO) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Неподдерживаемый тип медиа для HLS"
            );
        }

        coverAccessService.checkReadAccess(coverId);

        String relativePath = objectPath.startsWith("/")
                ? objectPath.substring(1)
                : objectPath;

        if (relativePath.isBlank()
                || relativePath.contains("\\")
                || relativePath.startsWith("/")
                || relativePath.contains("../")
                || relativePath.equals("..")
                || relativePath.contains("/./")
                || relativePath.contains("/..")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Некорректный путь к HLS-файлу"
            );
        }

        String objectKey = "hls/"
                + mediaType.name().toLowerCase(Locale.ROOT)
                + "/"
                + coverId
                + "/"
                + relativePath;

        String contentType = getContentType(relativePath);

        try {
            InputStream inputStream =
                    minioStorageService.downloadObject(objectKey);

            return new HlsFileResponse(
                    inputStream,
                    contentType
            );

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Не удалось получить HLS-файл",
                    e
            );
        }
    }

    private String getContentType(String path) {
        String extension = path.substring(path.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);

        return switch (extension) {
            case "m3u8" -> "application/vnd.apple.mpegurl";
            case "ts" -> "video/mp2t";
            default -> throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Неподдерживаемый тип HLS-файла"
            );
        };
    }
}
