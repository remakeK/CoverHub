package com.group.cover_hub.media.service;

import com.group.cover_hub.model.entity.MediaAsset;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.service.CrudLookupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Locale;
import java.util.stream.Stream;

@RequiredArgsConstructor
@Slf4j
public abstract class MediaProcessingService {

    protected final MediaAssetRepository mediaAssetRepository;
    protected final MinioStorageService minioStorageService;
    protected final FfmpegService ffmpegService;
    protected final CrudLookupService crudLookupService;

    @Value("${app.media.temp-dir}")
    private String tempDirectory;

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

            workDirectory = createWorkDirectory(
                    coverId, mediaType
            );

            Path inputPath = downloadOriginal(
                    media, workDirectory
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

            handleFailure(media, coverId, mediaType, e);

            Thread.currentThread().interrupt();

        } catch (Exception e) {

            handleFailure(media, coverId, mediaType, e);

        } finally {
            deleteDirectory(workDirectory);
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

    private Path createWorkDirectory(
            Long coverId,
            MediaType mediaType
    ) throws IOException {

        Path tempRoot = Path.of(tempDirectory);

        Files.createDirectories(tempRoot);

        return Files.createTempDirectory(
                tempRoot,
                "cover-"
                        + mediaType.name().toLowerCase(Locale.ROOT)
                        + "-" + coverId + "-"
        );
    }

    private Path downloadOriginal(
            MediaAsset media,
            Path workDirectory
    ) throws IOException {

        Path inputPath = workDirectory.resolve("input");

        try (InputStream inputStream =
                     minioStorageService.downloadObject(
                             media.getObjectKey()
                     )) {

            Files.copy(inputStream, inputPath);
        }

        return inputPath;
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

        if (media != null) {
            try {
                updateStatus(
                        media,
                        MediaStatus.PROCESSING_FAILED
                );
            } catch (Exception e) {
                log.error("Не удалось обновить статус медиа", e);
            }
        }

        try {
            onFailure(coverId, mediaType);
        } catch (Exception e) {
            log.error("Ошибка очистки результатов обработки", e);
        }
    }

    private void deleteDirectory(Path directory) {
        if (directory == null || !Files.exists(directory)) {
            return;
        }

        try (Stream<Path> paths = Files.walk(directory)) {

            for (Path path : paths
                    .sorted(Comparator.reverseOrder())
                    .toList()) {

                Files.deleteIfExists(path);
            }

        } catch (IOException | UncheckedIOException e) {
            log.error(
                    "Не удалось удалить директорию {}",
                    directory,
                    e
            );
        }
    }
}