package com.group.cover_hub.musicbrainz.util;

import java.util.Locale;

public class TrackTitleNormalizer {
    public static String cleanTitle(String title) {
        return title
                .replaceAll(
                        "(?i)\\s*\\([^)]*\\b(live|remix|remaster(?:ed)?|demo|acoustic|version|edit|cover)\\b[^)]*\\)\\s*$",
                        ""
                )
                .strip();
    }

    public static String normalize(String title) {
        return cleanTitle(title)
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }
}
