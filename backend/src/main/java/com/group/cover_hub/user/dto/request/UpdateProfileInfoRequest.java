package com.group.cover_hub.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileInfoRequest(
        @Size(
                max = 64,
                message = "Имя не должно превышать 64 символа"
        )
        @NotBlank
        String name,

        @Size(
                max = 1024,
                message = "Описание не должно превышать 255 символов"
        )
        String description
) {
}
