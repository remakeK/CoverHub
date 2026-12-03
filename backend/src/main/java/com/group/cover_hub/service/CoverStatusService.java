package com.group.cover_hub.service;

import com.group.cover_hub.media.service.MediaService;
import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CoverStatusService {
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverAccessService coverAccessService;
    private final CrudLookupService crudLookupService;
    private final MediaService mediaService;

    @Transactional
    public void publishCover(Long coverId) {
        Cover cover = crudLookupService.findCover(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        if (cover.getStatus() == CoverStatus.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Данный кавер уже опубликован"
            );
        }

        if (!mediaService.hasMediaSource(cover)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Кавер не содержит источников воспроизведения"
            );
        }

        if (mediaAssetRepository.existsByCover_IdAndMediaStatusNot(
                coverId, MediaStatus.PROCESSING_COMPLETED
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Есть необработанное медиа, публикация невозможна"
            );
        }

        cover.setStatus(CoverStatus.PUBLISHED);
    }
}