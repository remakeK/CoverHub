package com.group.cover_hub.media.infrastructure;

import com.group.cover_hub.common.model.enums.ProcessingType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class ImageProcessingService {
    private final FfmpegService ffmpegService;
    private final MinioStorageService minioStorageService;

    public String processAndUpload(
            Path inputPath,
            Path workDirectory,
            ProcessingType processingType,
            String objectKey
    ) throws IOException, InterruptedException {

        if (processingType != ProcessingType.COVER_THUMBNAIL
                && processingType != ProcessingType.USER_AVATAR) {

            throw new IllegalArgumentException(
                    "Неподдерживаемый тип обработки изображения"
            );
        }

        Path outputPath = workDirectory.resolve("image.webp");

        ffmpegService.process(
                inputPath,
                outputPath,
                processingType
        );

        if (!Files.isRegularFile(outputPath)
                || Files.size(outputPath) == 0) {

            throw new IllegalStateException(
                    "FFmpeg не создал изображение"
            );
        }

        long fileSize = Files.size(outputPath);

        minioStorageService.uploadObject(
                objectKey,
                Files.newInputStream(outputPath),
                fileSize,
                "image/webp"
        );

        return objectKey;
    }
}