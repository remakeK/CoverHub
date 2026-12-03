package com.group.cover_hub.media.util;

import java.util.regex.Pattern;

public class YoutubeUrlValidator {

    private static final Pattern YOUTUBE_URL_PATTERN = Pattern.compile(
            "^https?://(?:(?:www\\.|m\\.)?youtube\\.com/" +
                    "(?:watch\\?v=|shorts/|embed/)|youtu\\.be/)" +
                    "[a-zA-Z0-9_-]{11}(?:[?&#][^\\s]*)?$"
    );

    public static boolean isValid(String url) {
        return url != null && YOUTUBE_URL_PATTERN.matcher(url).matches();
    }

    public static void validate(String url) {
        if (!isValid(url)) {
            throw new IllegalArgumentException(
                    "Некорректный формат ссылки на YouTube"
            );
        }
    }
}