package com.group.cover_hub.media.service;

import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.repository.CoverRepository;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.service.CrudLookupService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ImageProcessingService extends MediaProcessingService {
    private final CoverRepository coverRepository;

    public ImageProcessingService(
            MediaAssetRepository mediaAssetRepository,
            MinioStorageService minioStorageService,
            FfmpegService ffmpegService,
            CrudLookupService crudLookupService,
            CoverRepository coverRepository
    ) {
        super(
                mediaAssetRepository,
                minioStorageService,
                ffmpegService,
                crudLookupService
        );

        this.coverRepository = coverRepository;
    }

    @Async("imageExecutor")
    public void processImageAsync(Long coverId) {
        processMedia(coverId, MediaType.IMAGE);
    }

    @Override
    protected void process(
            Long coverId,
            MediaType mediaType,
            Path inputPath,
            Path workDirectory
    ) throws IOException, InterruptedException {

        Path outputPath = workDirectory.resolve("preview.webp");

        ffmpegService.processing(
                inputPath,
                outputPath,
                "image"
        );

        if (!Files.isRegularFile(outputPath)
                || Files.size(outputPath) == 0) {

            throw new IllegalStateException(
                    "FFmpeg не создал изображение"
            );
        }

        String thumbnailKey =
                "processed-image/" + coverId + "/preview.webp";

        minioStorageService.uploadObject(
                thumbnailKey,
                Files.newInputStream(outputPath),
                Files.size(outputPath),
                "image/webp"
        );

        Cover cover = crudLookupService.findCover(coverId);

        cover.setThumbnailObjectKey(thumbnailKey);
        coverRepository.save(cover);
    }
}