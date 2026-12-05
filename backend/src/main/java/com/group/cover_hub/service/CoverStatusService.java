package com.group.cover_hub.service;

import com.group.cover_hub.exception.ResourceAlreadyHandled;
import com.group.cover_hub.exception.ResourceConflictException;
import com.group.cover_hub.media.cover.CoverMediaService;
import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoverStatusService {
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverAccessService coverAccessService;
    private final CrudLookupService crudLookupService;
    private final CoverMediaService coverMediaService;

    @Transactional
    public void publishCover(Long coverId) {
        Cover cover = crudLookupService.findCover(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        if (cover.getStatus() == CoverStatus.PUBLISHED) {
            throw new ResourceAlreadyHandled(
                    "COVER_ALREADY_PUBLISHED",
                    "Данный кавер уже опубликован"
            );
        }

        if (!coverMediaService.hasMediaSource(cover)) {
            throw new ResourceConflictException(
                    "MEDIA_SOURCE_REQUIRED",
                    "Кавер не содержит источников воспроизведения"
            );
        }

        if (mediaAssetRepository.existsByCover_IdAndMediaStatusNot(
                coverId, MediaStatus.PROCESSING_COMPLETED
        )) {
            throw new ResourceConflictException(
                    "MEDIA_NOT_PROCESSED",
                    "Есть необработанное медиа, публикация невозможна"
            );
        }

        cover.setStatus(CoverStatus.PUBLISHED);
    }
}
