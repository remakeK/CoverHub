package com.group.cover_hub.media.util;

import com.group.cover_hub.common.model.enums.MediaType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Locale;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MediaObjectKeys {

    public static String hlsPrefix(
            Long coverId,
            MediaType mediaType
    ) {
        return "hls/"
                + mediaType.name().toLowerCase(Locale.ROOT)
                + "/"
                + coverId
                + "/";
    }

    public static String hlsMaster(
            Long coverId,
            MediaType mediaType
    ) {
        return hlsPrefix(coverId, mediaType)
                + "master.m3u8";
    }

    public static String coverThumbnail(Long coverId) {
        return "processed-image/preview/"
                + coverId
                + "/preview.webp";
    }

    public static String userAvatar(Long userId) {
        return "processed-image/user-avatar/"
                + userId
                + "/"
                + UUID.randomUUID()
                + ".webp";
    }

    public static String coverOriginal(
            MediaType mediaType,
            String extension
    ) {
        return mediaType.name().toLowerCase(Locale.ROOT)
                + "/"
                + UUID.randomUUID()
                + extension.toLowerCase(Locale.ROOT);
    }
}