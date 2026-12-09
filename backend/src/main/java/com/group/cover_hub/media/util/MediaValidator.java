package com.group.cover_hub.media.util;

import com.group.cover_hub.common.exception.UnsupportedMediaTypeException;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.common.model.enums.SupportedAudioType;
import com.group.cover_hub.common.model.enums.SupportedImageType;
import com.group.cover_hub.common.model.enums.SupportedVideoType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.Locale;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MediaValidator {
    public static boolean isSupportedAudioExtension(String extension) {
        try {
            SupportedAudioType.valueOf(extension.substring(1));
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isSupportedAudioMime(String mimeType) {
        return mimeType.equals("audio/mpeg")
                || mimeType.equals("audio/wav")
                || mimeType.equals("audio/x-wav");
    }

    public static boolean isSupportedVideoExtension(String extension) {
        try {
            SupportedVideoType.valueOf(extension.substring(1));
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isSupportedImageExtension(String extension) {
        try {
            SupportedImageType.valueOf(extension.substring(1));
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isSupportedImageMime(String mimeType) {
        return mimeType.equals("image/png") || mimeType.equals("image/jpeg");
    }

    public static String getExtension(String originalFilename) {
        if (originalFilename == null) {
            return "";
        }

        int dotIndex = originalFilename.lastIndexOf('.');

        if (dotIndex < 0) {
            return "";
        }

        return originalFilename
                .substring(dotIndex)
                .toUpperCase(Locale.ROOT);
    }


    public static boolean isHlsFile(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        return name.endsWith(".m3u8")
                || name.endsWith(".ts")
                || name.endsWith(".m4s")
                || name.endsWith(".mp4")
                || name.endsWith(".aac");
    }

    public static void validate(
            MultipartFile file,
            MediaType mediaType,
            String extension
    ) {

        if (extension.isEmpty()) {
            throw new IllegalArgumentException(
                    "Файл не имеет расширения"
            );
        }

        String mimeType = file.getContentType();
        if (mimeType == null || mimeType.isBlank()) {
            throw new IllegalArgumentException(
                    "Не удалось определить MIME-тип файла: " + mimeType
            );
        }

        mimeType = mimeType.toLowerCase(Locale.ROOT);

        boolean valid = switch (mediaType) {
            case AUDIO ->
                    MediaValidator.isSupportedAudioExtension(extension)
                            && MediaValidator.isSupportedAudioMime(mimeType);

            case VIDEO ->
                    MediaValidator.isSupportedVideoExtension(extension)
                            && mimeType.equals("video/mp4");

            case IMAGE ->
                    MediaValidator.isSupportedImageExtension(extension)
                            && MediaValidator.isSupportedImageMime(mimeType);
        };

        if (!valid) {
            throw new UnsupportedMediaTypeException(
                    "Недопустимое сочетание расширения и MIME-типа"
            );
        }
    }
}
