package com.group.cover_hub.cover.enums;

import java.util.Locale;

public enum RatingFilterRequest {
    ALL,
    POSITIVE,
    NEGATIVE;

    public static RatingFilterRequest fromString(String input){
        if (input == null) {
            return ALL;
        }

        try {
            return valueOf(input.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Указано неподдерживаемое значение для фильтра по рейтингу",
                    e
            );
        }
    }
}
