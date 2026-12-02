package com.group.cover_hub.media.service;

import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.model.entity.MediaAsset;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HlsTaskService {
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverAccessService coverAccessService;
    private final HlsProcessingService hlsProcessingService;

    public void startProcessing(Long coverId, MediaType mediaType) {
        if (mediaType != MediaType.VIDEO && mediaType != MediaType.AUDIO) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый тип медиа"
            );
        }
        coverAccessService.checkOwnershipOrAdmin(coverId);

        MediaAsset media = mediaAssetRepository
                .findByCover_IdAndMediaType(coverId, mediaType)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Медиа не найдено"
                        )
                );

        MediaStatus previousStatus = media.getMediaStatus();

        if (previousStatus == MediaStatus.PROCESSING || previousStatus == MediaStatus.QUEUED) {
            throw new IllegalStateException(
                    "Медиа уже находится в обработке"
            );
        }

        media.setMediaStatus(MediaStatus.QUEUED);
        mediaAssetRepository.save(media);

        try {
            hlsProcessingService.processMediaAsync(coverId, mediaType);
        } catch (TaskRejectedException e) {
            media.setMediaStatus(previousStatus);
            mediaAssetRepository.save(media);

            throw e;
        }
    }
}