package com.group.cover_hub.media.service;

import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.media.util.MediaValidator;
import com.group.cover_hub.repository.CoverRepository;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.service.CrudLookupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Locale;
import java.util.stream.Stream;

@Service
@Slf4j
public class HlsProcessingService extends MediaProcessingService {
    private final CoverRepository coverRepository;

    public HlsProcessingService(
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

        Cover cover = crudLookupService.findCover(coverId);

        cover.setStatus(CoverStatus.PROCESSING);
        coverRepository.save(cover);

        String mediaTypeString =
                mediaType.name().toLowerCase(Locale.ROOT);

        Path hlsDirectory = workDirectory
                .resolve("hls")
                .resolve(mediaTypeString);

        String hlsPrefix = "hls/"
                + mediaTypeString
                + "/"
                + coverId;

        ffmpegService.processing(
                inputPath,
                hlsDirectory,
                mediaTypeString
        );

        Path masterPlaylist =
                hlsDirectory.resolve("master.m3u8");

        if (!Files.isRegularFile(masterPlaylist)) {
            throw new IOException(
                    "FFmpeg не создал master.m3u8"
            );
        }

        minioStorageService.deleteHls(coverId, mediaType);

        uploadHlsFiles(hlsDirectory, hlsPrefix);

        String masterKey = hlsPrefix + "/master.m3u8";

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
                mediaAssetRepository.existsByCover_IdAndMediaTypeInAndMediaStatusNot(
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
        try {
            minioStorageService.deleteHls(coverId, mediaType);
        } catch (IOException e) {
            log.error(
                    "Не удалось удалить HLS-файлы кавера {}",
                    coverId,
                    e
            );
        }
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

                String objectKey =
                        hlsPrefix + "/" + relativePath;

                minioStorageService.uploadObject(
                        objectKey,
                        Files.newInputStream(file),
                        Files.size(file),
                        getContentType(file)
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