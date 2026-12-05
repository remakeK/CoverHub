package com.group.cover_hub.media.service;

import com.group.cover_hub.exception.ResourceConflictException;
import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.media.util.YoutubeUrlValidator;
import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.entity.MediaAsset;
import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.service.CrudLookupService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumSet;

@Service
@RequiredArgsConstructor
public class MediaService {
    private final MinioStorageService minioStorageService;
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverAccessService coverAccessService;
    private final CrudLookupService crudLookupService;

    @Transactional
    public void delete(Long coverId, MediaType mediaType) {
        Cover cover = crudLookupService.findCover(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        MediaAsset mediaAsset = crudLookupService
                .findMediaAssetByCoverIdAndMediaType(coverId, mediaType);

        if (hasActiveProcessing(mediaAsset)) {
            throw new ResourceConflictException(
                    "MEDIA_PROCESSING_ACTIVE",
                    "Нельзя удалить медиафайл во время обработки"
            );
        }

        deleteMediaAsset(cover, mediaAsset);

        if (!hasMediaSource(cover)) {
            cover.setStatus(CoverStatus.DRAFT);
        }
    }

    @Transactional
    public void deleteAllByCover(Cover cover){
        coverAccessService.checkOwnershipOrAdmin(cover);

        for (MediaAsset mediaAsset: new ArrayList<>(cover.getMediaAssets())){
            deleteMediaAsset(cover, mediaAsset);
        }
    }

    public MediaStatus getMediaStatus(Long coverId, MediaType mediaType) {
        coverAccessService.checkReadAccess(coverId);

        return mediaAssetRepository
                .findMediaStatus(coverId, mediaType)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                null,
                                "MEDIA_NOT_FOUND",
                                "Медиа не найдено"
                        )
                );
    }

    public InputStream getThumbnail(Long coverId) {
        Cover cover = crudLookupService.findCover(coverId);
        coverAccessService.checkReadAccess(cover);

        String thumbnailKey = cover.getThumbnailObjectKey();

        if (thumbnailKey == null || thumbnailKey.isBlank()) {
            throw new ResourceNotFoundException(
                    null,
                    "THUMBNAIL_NOT_FOUND",
                    "Превью кавера не найдено"
            );
        }

        return minioStorageService.downloadObject(thumbnailKey);
    }

    @Transactional
    public String setYoutube(Long coverId, String youtubeUrl){
        Cover cover = crudLookupService.findCover(coverId);
        coverAccessService.checkOwnershipOrAdmin(cover);

        if(youtubeUrl != null){
            youtubeUrl = youtubeUrl.strip();
        }
        YoutubeUrlValidator.validate(youtubeUrl);

        cover.setYoutubeUrl(youtubeUrl);

        if(cover.getStatus() == CoverStatus.DRAFT){
            cover.setStatus(CoverStatus.UPLOADED);
        }

        return youtubeUrl;
    }


    @Transactional
    public void deleteYoutube(Long coverId){
        Cover cover = crudLookupService.findCover(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        cover.setYoutubeUrl(null);

        if (!hasMediaSource(cover)){
            cover.setStatus(CoverStatus.DRAFT);
        }
    }

    public boolean hasActiveProcessing(Long coverId){
        return mediaAssetRepository.existsByCover_IdAndMediaStatusIn(
                coverId,
                EnumSet.of(MediaStatus.PROCESSING, MediaStatus.QUEUED)
        );
    }

    public boolean hasActiveProcessing(MediaAsset mediaAsset){
        return (mediaAsset.getMediaStatus() == MediaStatus.PROCESSING ||
                mediaAsset.getMediaStatus() == MediaStatus.QUEUED);
    }

    private void deleteMediaAsset(Cover cover, MediaAsset mediaAsset) {
        MediaType mediaType = mediaAsset.getMediaType();

        if (mediaType == MediaType.IMAGE) {
            if (cover.getThumbnailObjectKey() != null) {
                minioStorageService.delete(cover.getThumbnailObjectKey());
            }
        } else {
            minioStorageService.deleteHls(cover.getId(), mediaType);
        }

        minioStorageService.delete(mediaAsset.getObjectKey());
        cover.getMediaAssets().remove(mediaAsset);
        mediaAssetRepository.delete(mediaAsset);
        switch (mediaType){
            case VIDEO ->  cover.setVideoHlsMasterObjectKey(null);
            case AUDIO -> cover.setAudioHlsMasterObjectKey(null);
            case IMAGE -> cover.setThumbnailObjectKey(null);
        }
    }

    public boolean hasMediaSource(Cover cover){
        return mediaAssetRepository.existsByCover_IdAndMediaTypeIn(
                    cover.getId(), EnumSet.of(MediaType.AUDIO, MediaType.VIDEO)
                    )
                || (cover.getYoutubeUrl() != null && !cover.getYoutubeUrl().isBlank());
    }
}
