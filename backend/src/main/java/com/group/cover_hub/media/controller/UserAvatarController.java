package com.group.cover_hub.media.controller;

import com.group.cover_hub.media.user.UserAvatarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/users/media")
@RequiredArgsConstructor
public class UserAvatarController {
    private final UserAvatarService userAvatarService;

    @GetMapping("/{userId}/avatar")
    public ResponseEntity<StreamingResponseBody> getAvatar(@PathVariable Long userId)
            throws IOException {
        InputStream inputStream = userAvatarService.getAvatar(userId);

        StreamingResponseBody responseBody = outputStream -> {
            try (inputStream) {
                inputStream.transferTo(outputStream);
            }
        };

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.valueOf("image/webp"))
                .body(responseBody);
    }

    @PostMapping("/avatar")
    public ResponseEntity<String> uploadAvatar(@RequestParam MultipartFile file) {
        userAvatarService.uploadAvatar(file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Файл успешно загружен.");
    }

    @DeleteMapping("/avatar")
    public ResponseEntity<Void> deleteAvatar() {
        userAvatarService.deleteAvatar();

        return ResponseEntity.noContent().build();
    }
}
