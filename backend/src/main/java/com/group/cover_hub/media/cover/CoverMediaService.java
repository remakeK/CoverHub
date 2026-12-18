package com.group.cover_hub.media.cover;

import com.group.cover_hub.common.exception.ResourceAlreadyExistsException;
import com.group.cover_hub.common.exception.ResourceConflictException;
import com.group.cover_hub.common.exception.ResourceNotFoundException;
import com.group.cover_hub.common.exception.StorageException;
import com.group.cover_hub.media.dto.other.MediaDownloadResource;
import com.group.cover_hub.media.infrastructure.MinioStorageService;
import com.group.cover_hub.media.util.MediaMapper;
import com.group.cover_hub.media.util.MediaObjectKeys;
import com.group.cover_hub.media.util.MediaValidator;
import com.group.cover_hub.media.util.YoutubeUrlValidator;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.entity.MediaAsset;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.common.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.common.service.CrudLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumSet;

@Service
@RequiredArgsConstructor
public class CoverMediaService {

    private final MinioStorageService minioStorageService;
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverAccessService coverAccessService;
    private final CrudLookupService crudLookupService;
    private final MediaMapper mediaMapper;

    @Transactional
    public String upload(
            Long coverId,
            MultipartFile file,
            MediaType mediaType
    ) {
        Cover cover = crudLookupService.findCover(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Пустой файл");
        }

        String extension = MediaValidator.getExtension(
                file.getOriginalFilename()
        );

        MediaValidator.validate(file, mediaType, extension);

        if (mediaAssetRepository.existsByCover_IdAndMediaType(
                coverId, mediaType
        )) {
            throw new ResourceAlreadyExistsException(
                    "mediaType",
                    "MEDIA_ALREADY_EXISTS",
                    "Медиа данного типа уже существует"
            );
        }

        String objectKey = MediaObjectKeys.coverOriginal(
                mediaType,
                extension
        );

        try {
            minioStorageService.uploadObject(
                    objectKey,
                    file.getInputStream(),
                    file.getSize(),
                    file.getContentType()
            );

            MediaAsset mediaAsset = new MediaAsset();

            mediaAsset.setCover(cover);
            mediaAsset.setMediaType(mediaType);
            mediaAsset.setMediaStatus(MediaStatus.UPLOADED);
            mediaAsset.setObjectKey(objectKey);
            mediaAsset.setOriginalFileName(file.getOriginalFilename());
            mediaAsset.setMimeType(file.getContentType());
            mediaAsset.setFileSize(file.getSize());

            if (mediaType != MediaType.IMAGE) {
                cover.setStatus(CoverStatus.UPLOADED);
            }

            mediaAssetRepository.saveAndFlush(mediaAsset);

            return objectKey;

        } catch (IOException e) {
            throw new StorageException(
                    "MEDIA_FILE_READ_FAILED",
                    "Не удалось прочитать загруженный файл",
                    e
            );

        } catch (RuntimeException e) {
            try {
                minioStorageService.delete(objectKey);
            } catch (StorageException cleanupException) {
                e.addSuppressed(cleanupException);
            }

            throw e;
        }
    }

    @Transactional(readOnly = true)
    public MediaDownloadResource download(Long coverId, MediaType mediaType) {
        MediaAsset mediaAsset = crudLookupService
                .findMediaAssetByCoverIdAndMediaType(
                        coverId, mediaType
                );

        coverAccessService.checkReadAccess(mediaAsset.getCover());

        return mediaMapper.toMediaDownloadResponse(
                    minioStorageService.downloadObject(mediaAsset.getObjectKey()),
                    mediaAsset
                );

    }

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
                    "Обложка кавера не найдена"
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

    public boolean hasMediaSource(Cover cover){
        return mediaAssetRepository.existsByCover_IdAndMediaTypeIn(
                cover.getId(), EnumSet.of(MediaType.AUDIO, MediaType.VIDEO)
        )
                || (cover.getYoutubeUrl() != null && !cover.getYoutubeUrl().isBlank());
    }

    public boolean hasActiveProcessing(MediaAsset mediaAsset) {
        return mediaAsset.getMediaStatus() == MediaStatus.PROCESSING
                || mediaAsset.getMediaStatus() == MediaStatus.QUEUED;
    }

    public boolean hasActiveProcessing(Long coverId) {
        return mediaAssetRepository.existsByCover_IdAndMediaStatusIn(
                coverId,
                EnumSet.of(
                        MediaStatus.PROCESSING,
                        MediaStatus.QUEUED
                )
        );
    }

    private void deleteMediaAsset(Cover cover, MediaAsset mediaAsset) {
        MediaType mediaType = mediaAsset.getMediaType();

        if (mediaType == MediaType.IMAGE) {
            if (cover.getThumbnailObjectKey() != null) {
                minioStorageService.delete(cover.getThumbnailObjectKey());
            }
        } else {
            minioStorageService.deleteByPrefix(
                    MediaObjectKeys.hlsPrefix(cover.getId(), mediaType)
            );
        }

        minioStorageService.delete(mediaAsset.getObjectKey());
        cover.getMediaAssets().remove(mediaAsset);
        mediaAssetRepository.delete(mediaAsset);
        switch (mediaType) {
            case VIDEO -> cover.setVideoHlsMasterObjectKey(null);
            case AUDIO -> cover.setAudioHlsMasterObjectKey(null);
            case IMAGE -> cover.setThumbnailObjectKey(null);
        }
    }
}
