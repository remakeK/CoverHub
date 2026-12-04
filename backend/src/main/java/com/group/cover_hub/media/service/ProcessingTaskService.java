package com.group.cover_hub.media.service;

import com.group.cover_hub.exception.ResourceAlreadyHandled;
import com.group.cover_hub.model.entity.MediaAsset;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.service.CrudLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProcessingTaskService {
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverAccessService coverAccessService;
    private final HlsProcessingService hlsProcessingService;
    private final ImageProcessingService imageProcessingService;
    private final CrudLookupService crudLookupService;

    public void startProcessing(Long coverId, MediaType mediaType) {
        if (mediaType != MediaType.VIDEO && mediaType != MediaType.AUDIO && mediaType != MediaType.IMAGE) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый тип медиа"
            );
        }
        coverAccessService.checkOwnershipOrAdmin(coverId);

        MediaAsset media = crudLookupService.findMediaAssetByCoverIdAndMediaType(
                coverId, mediaType
        );

        MediaStatus previousStatus = media.getMediaStatus();

        if (previousStatus == MediaStatus.PROCESSING
                || previousStatus == MediaStatus.QUEUED) {

            throw new ResourceAlreadyHandled(
                    "MEDIA_PROCESSING_ACTIVE",
                    "Медиа уже находится в обработке"
            );
        }

        if (previousStatus == MediaStatus.PROCESSING_COMPLETED) {
            throw new ResourceAlreadyHandled(
                    "MEDIA_ALREADY_PROCESSED",
                    "Данное медиа уже обработано"
            );
        }

        media.setMediaStatus(MediaStatus.QUEUED);
        mediaAssetRepository.save(media);

        try {
            switch (mediaType) {
                case IMAGE ->
                        imageProcessingService.processImageAsync(coverId);

                case VIDEO, AUDIO ->
                        hlsProcessingService.processMediaAsync(
                                coverId, mediaType
                        );
            }
        } catch (TaskRejectedException e) {
            media.setMediaStatus(previousStatus);
            mediaAssetRepository.save(media);

            throw e;
        }
    }
}