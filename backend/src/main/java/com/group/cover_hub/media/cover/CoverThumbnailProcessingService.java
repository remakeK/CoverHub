package com.group.cover_hub.media.cover;

import com.group.cover_hub.media.infrastructure.ImageProcessingService;
import com.group.cover_hub.media.infrastructure.TemporaryFileService;
import com.group.cover_hub.media.util.MediaObjectKeys;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.media.enums.ProcessingType;
import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.common.repository.MediaAssetRepository;
import com.group.cover_hub.common.service.CrudLookupService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;

@Service
public class CoverThumbnailProcessingService extends CoverMediaProcessingService {
    private final ImageProcessingService imageProcessingService;
    private final CoverRepository coverRepository;

    public CoverThumbnailProcessingService(
            MediaAssetRepository mediaAssetRepository,
            CrudLookupService crudLookupService,
            TemporaryFileService temporaryFileService,
            ImageProcessingService imageProcessingService,
            CoverRepository coverRepository
    ) {
        super(
                mediaAssetRepository,
                crudLookupService,
                temporaryFileService
        );

        this.imageProcessingService = imageProcessingService;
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

        String thumbnailKey = MediaObjectKeys.coverThumbnail(coverId);

        imageProcessingService.processAndUpload(
                inputPath,
                workDirectory,
                ProcessingType.COVER_THUMBNAIL,
                thumbnailKey
        );

        Cover cover = crudLookupService.findCover(coverId);

        cover.setThumbnailObjectKey(thumbnailKey);
        coverRepository.save(cover);
    }

    @Override
    protected void afterProcessing(Long coverId, MediaType mediaType) {
        boolean hasUnprocessedMedia = mediaAssetRepository
                .existsByCover_IdAndMediaStatusNot(
                        coverId,
                        MediaStatus.PROCESSING_COMPLETED
                );

        if (!hasUnprocessedMedia) {
            Cover cover = crudLookupService.findCover(coverId);
            cover.setStatus(CoverStatus.PROCESSING_COMPLETED);
            coverRepository.save(cover);
        }
    }
}
