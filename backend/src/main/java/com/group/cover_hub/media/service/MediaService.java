package com.group.cover_hub.media.service;

import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.entity.MediaAsset;
import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.model.enums.MediaStatus;
import com.group.cover_hub.model.enums.MediaType;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.service.CrudLookupService;
import io.minio.errors.MinioException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class MediaService {
    private final MinioStorageService minioStorageService;
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverAccessService coverAccessService;
    private final CrudLookupService crudLookupService;

    @Transactional
    public void delete(Long coverId, MediaType mediaType) throws IOException, MinioException {
        Cover cover = crudLookupService.findCover(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        MediaAsset mediaAsset = crudLookupService
                .findMediaAssetByCoverIdAndMediaType(coverId, mediaType);

        deleteMediaAsset(cover, mediaAsset);

        if (!mediaAssetRepository.existsByCover_Id(coverId) && cover.getYoutubeUrl() == null) {
            cover.setStatus(CoverStatus.DRAFT);
        }
    }

    @Transactional
    public void deleteAllByCover(Cover cover) throws MinioException, IOException {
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
                        new ResourceNotFoundException("Медиа не найдено")
                );
    }

    @Transactional(rollbackOn = Exception.class)
    private void deleteMediaAsset(Cover cover, MediaAsset mediaAsset)
        throws IOException, MinioException{
        MediaType mediaType = mediaAsset.getMediaType();

        if(mediaType != MediaType.IMAGE){
            minioStorageService.deleteHls(
                    cover.getId(),
                    mediaType
            );
        }

        minioStorageService.delete(mediaAsset.getObjectKey());
        cover.getMediaAssets().remove(mediaAsset);
        mediaAssetRepository.delete(mediaAsset);
        switch (mediaType){
            case VIDEO ->  cover.setVideoHlsMasterObjectKey(null);
            case AUDIO -> cover.setAudioHlsMasterObjectKey(null);
            case IMAGE -> cover.setThumbnailUrl(null);
        }
    }
}
