package com.group.cover_hub.media.cover;

import com.group.cover_hub.media.infrastructure.FfmpegService;
import com.group.cover_hub.media.infrastructure.MinioStorageService;
import com.group.cover_hub.media.infrastructure.TemporaryFileService;
import com.group.cover_hub.media.util.MediaObjectKeys;
import com.group.cover_hub.media.util.MediaValidator;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.common.model.enums.ProcessingType;
import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.common.repository.MediaAssetRepository;
import com.group.cover_hub.common.service.CrudLookupService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Locale;
import java.util.stream.Stream;

@Service
public class CoverHlsProcessingService extends CoverMediaProcessingService {

    private final CoverRepository coverRepository;
    private final FfmpegService ffmpegService;
    private final MinioStorageService minioStorageService;

    public CoverHlsProcessingService(
            MediaAssetRepository mediaAssetRepository,
            CrudLookupService crudLookupService,
            TemporaryFileService temporaryFileService,
            CoverRepository coverRepository,
            FfmpegService ffmpegService,
            MinioStorageService minioStorageService
    ) {
        super(
                mediaAssetRepository,
                crudLookupService,
                temporaryFileService
        );

        this.coverRepository = coverRepository;
        this.ffmpegService = ffmpegService;
        this.minioStorageService = minioStorageService;
    }

    @Async("hlsExecutor")
    public void processMediaAsync(
            Long coverId,
            MediaType mediaType
    ) {
        if (mediaType != MediaType.AUDIO
                && mediaType != MediaType.VIDEO) {

            throw new IllegalArgumentException(
                    "Неподдерживаемый тип медиа для HLS"
            );
        }

        processMedia(coverId, mediaType);
    }

    @Override
    protected void process(
            Long coverId,
            MediaType mediaType,
            Path inputPath,
            Path workDirectory
    ) throws IOException, InterruptedException {

        ProcessingType processingType = switch (mediaType) {
            case AUDIO -> ProcessingType.AUDIO_HLS;
            case VIDEO -> ProcessingType.VIDEO_HLS;
            default -> throw new IllegalArgumentException(
                    "Неподдерживаемый тип медиа для HLS"
            );
        };

        Cover cover = crudLookupService.findCover(coverId);

        cover.setStatus(CoverStatus.PROCESSING);
        coverRepository.save(cover);

        Path hlsDirectory = workDirectory.resolve("hls");

        ffmpegService.process(
                inputPath,
                hlsDirectory,
                processingType
        );

        Path masterPlaylist =
                hlsDirectory.resolve("master.m3u8");

        if (!Files.isRegularFile(masterPlaylist)
                || Files.size(masterPlaylist) == 0) {

            throw new IOException(
                    "FFmpeg не создал master.m3u8"
            );
        }

        String hlsPrefix = MediaObjectKeys.hlsPrefix(
                coverId,
                mediaType
        );

        minioStorageService.deleteByPrefix(hlsPrefix);

        uploadHlsFiles(hlsDirectory, hlsPrefix);

        String masterKey = MediaObjectKeys.hlsMaster(
                coverId,
                mediaType
        );

        cover = crudLookupService.findCover(coverId);

        switch (mediaType) {
            case AUDIO ->
                    cover.setAudioHlsMasterObjectKey(masterKey);

            case VIDEO ->
                    cover.setVideoHlsMasterObjectKey(masterKey);

            default ->
                    throw new IllegalArgumentException(
                            "Неподдерживаемый тип медиа"
                    );
        }

        coverRepository.save(cover);
    }

    @Override
    protected void afterProcessing(
            Long coverId,
            MediaType mediaType
    ) {
        boolean hasUnprocessedMedia =
                mediaAssetRepository
                        .existsByCover_IdAndMediaTypeInAndMediaStatusNot(
                                coverId,
                                EnumSet.of(
                                        MediaType.AUDIO,
                                        MediaType.VIDEO
                                ),
                                MediaStatus.PROCESSING_COMPLETED
                        );

        if (!hasUnprocessedMedia) {
            Cover cover = crudLookupService.findCover(coverId);

            cover.setStatus(CoverStatus.PROCESSING_COMPLETED);
            coverRepository.save(cover);
        }
    }

    @Override
    protected void onFailure(
            Long coverId,
            MediaType mediaType
    ) {
        minioStorageService.deleteByPrefix(
                MediaObjectKeys.hlsPrefix(coverId, mediaType)
        );
    }

    private void uploadHlsFiles(
            Path hlsDirectory,
            String hlsPrefix
    ) throws IOException {

        try (Stream<Path> paths = Files.walk(hlsDirectory)) {

            for (Path file : paths
                    .filter(Files::isRegularFile)
                    .filter(MediaValidator::isHlsFile)
                    .toList()) {

                String relativePath = hlsDirectory
                        .relativize(file)
                        .toString()
                        .replace('\\', '/');

                String objectKey = hlsPrefix + relativePath;

                long fileSize = Files.size(file);
                String contentType = getContentType(file);

                minioStorageService.uploadObject(
                        objectKey,
                        Files.newInputStream(file),
                        fileSize,
                        contentType
                );
            }
        }
    }

    private String getContentType(Path file) {

        String name = file.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        if (name.endsWith(".m3u8")) {
            return "application/vnd.apple.mpegurl";
        }

        if (name.endsWith(".ts")) {
            return "video/mp2t";
        }

        return "application/octet-stream";
    }
}