package com.group.cover_hub.user.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileInfoRequest(
        @Size(
                max = 64,
                message = "Имя не должно превышать 64 символа"
        )
        @Pattern(
                regexp = ".*\\S.*",
                message = "Имя не может быть пустым"
        )
        String name,

        @Size(
                max = 1024,
                message = "Описание не должно превышать 1024 символа"
        )
        String description
) {
}
