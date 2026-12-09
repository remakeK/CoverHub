package com.group.cover_hub.common.model.enums;

import java.util.Locale;

public enum MediaType {
    AUDIO,
    VIDEO,
    IMAGE;

    public static MediaType fromString(String input) {
        if (input == null) {
            throw new IllegalArgumentException(
                    "Тип медиа не указан"
            );
        }

        try {
            return valueOf(input.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Указан неподдерживаемый тип медиа",
                    e
            );
        }
    }
}