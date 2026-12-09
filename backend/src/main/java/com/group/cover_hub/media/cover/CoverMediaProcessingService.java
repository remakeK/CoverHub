package com.group.cover_hub.media.cover;

import com.group.cover_hub.media.infrastructure.TemporaryFileService;
import com.group.cover_hub.common.model.entity.MediaAsset;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.common.repository.MediaAssetRepository;
import com.group.cover_hub.common.service.CrudLookupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

@RequiredArgsConstructor
@Slf4j
public abstract class CoverMediaProcessingService {

    protected final MediaAssetRepository mediaAssetRepository;
    protected final CrudLookupService crudLookupService;

    private final TemporaryFileService temporaryFileService;

    protected final void processMedia(
            Long coverId,
            MediaType mediaType
    ) {
        MediaAsset media = null;
        Path workDirectory = null;

        try {
            media = crudLookupService
                    .findMediaAssetByCoverIdAndMediaType(
                            coverId, mediaType
                    );

            updateStatus(media, MediaStatus.PROCESSING);

            String prefix = "cover-"
                    + mediaType.name().toLowerCase(Locale.ROOT)
                    + "-" + coverId + "-";

            workDirectory = temporaryFileService
                    .createWorkDirectory(prefix);

            Path inputPath = temporaryFileService.downloadToFile(
                    media.getObjectKey(),
                    workDirectory.resolve("input")
            );

            process(
                    coverId,
                    mediaType,
                    inputPath,
                    workDirectory
            );

            updateStatus(
                    media,
                    MediaStatus.PROCESSING_COMPLETED
            );

            afterProcessing(coverId, mediaType);

        } catch (InterruptedException e) {

            try {
                handleFailure(media, coverId, mediaType, e);
            } finally {
                Thread.currentThread().interrupt();
            }

        } catch (Exception e) {

            handleFailure(media, coverId, mediaType, e);

        } finally {

            temporaryFileService.deleteDirectory(workDirectory);
        }
    }

    protected abstract void process(
            Long coverId,
            MediaType mediaType,
            Path inputPath,
            Path workDirectory
    ) throws IOException, InterruptedException;

    protected void afterProcessing(
            Long coverId,
            MediaType mediaType
    ) {
    }

    protected void onFailure(
            Long coverId,
            MediaType mediaType
    ) {
    }

    private void updateStatus(
            MediaAsset media,
            MediaStatus status
    ) {
        media.setMediaStatus(status);
        mediaAssetRepository.save(media);
    }

    private void handleFailure(
            MediaAsset media,
            Long coverId,
            MediaType mediaType,
            Exception exception
    ) {
        log.error(
                "Ошибка обработки медиа {} кавера {}",
                mediaType,
                coverId,
                exception
        );

        if (media == null) {
            return;
        }

        try {
            updateStatus(
                    media,
                    MediaStatus.PROCESSING_FAILED
            );
        } catch (Exception e) {
            log.error("Не удалось обновить статус медиа", e);
        }

        try {
            onFailure(coverId, mediaType);
        } catch (Exception e) {
            log.error("Ошибка очистки результатов обработки", e);
        }
    }
}