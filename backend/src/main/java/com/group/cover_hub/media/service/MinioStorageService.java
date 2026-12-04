package com.group.cover_hub.media.service;

import com.group.cover_hub.exception.ResourceAlreadyExistsException;
import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.exception.StorageException;
import com.group.cover_hub.exception.UnsupportedMediaTypeException;
import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.entity.MediaAsset;
import com.group.cover_hub.model.enums.*;
import com.group.cover_hub.media.util.MediaValidator;
import com.group.cover_hub.repository.CoverRepository;
import com.group.cover_hub.repository.MediaAssetRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.service.CrudLookupService;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.messages.Item;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MinioStorageService {
    private final MinioClient minioClient;
    private final MediaAssetRepository mediaAssetRepository;
    private final CoverRepository coverRepository;
    private final CoverAccessService coverAccessService;
    private final CrudLookupService crudLookupService;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Transactional
    public String upload(Long coverId, MultipartFile file, MediaType mediaType) {
        Cover cover = crudLookupService.findCover(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Пустой файл");
        }

        String extension = MediaValidator.getExtension(file.getOriginalFilename());
        validate(file, mediaType, extension);

        String folder = switch (mediaType) {
            case AUDIO -> "audio";
            case VIDEO -> "video";
            case IMAGE -> "image";
        };

        String objectKey = folder + "/" + UUID.randomUUID() + extension;

        if (mediaAssetRepository.existsByCover_IdAndMediaType(
                coverId, mediaType
        )) {
            throw new ResourceAlreadyExistsException(
                    "mediaType",
                    "MEDIA_ALREADY_EXISTS",
                    "Для этого кавера уже загружен файл типа " + mediaType
            );
        }

        MediaAsset mediaAsset = new MediaAsset();
        mediaAsset.setMediaType(mediaType);
        mediaAsset.setCover(cover);
        mediaAsset.setOriginalFileName(file.getOriginalFilename());
        mediaAsset.setMimeType(file.getContentType());
        mediaAsset.setFileSize(file.getSize());
        mediaAsset.setObjectKey(objectKey);
        mediaAsset.setMediaStatus(MediaStatus.DRAFT);


        try {
            uploadObject(
                    objectKey,
                    file.getInputStream(),
                    file.getSize(),
                    file.getContentType()
            );

            mediaAsset.setMediaStatus(MediaStatus.UPLOADED);

            if (mediaType == MediaType.VIDEO
                    || mediaType == MediaType.AUDIO) {

                cover.setStatus(CoverStatus.UPLOADED);
                coverRepository.save(cover);
            }

            mediaAssetRepository.save(mediaAsset);

        } catch (IOException e) {

            throw new StorageException(
                    "MEDIA_FILE_READ_FAILED",
                    "Не удалось прочитать загруженный файл",
                    e
            );

        } catch (StorageException e) {

            try {
                delete(objectKey);
            } catch (StorageException ex) {
                e.addSuppressed(ex);
            }

            throw e;
        }


        return objectKey;
    }

    public InputStream download(Long coverId, MediaType mediaType) {
        MediaAsset mediaAsset = crudLookupService
                .findMediaAssetByCoverIdAndMediaType(
                        coverId, mediaType
                );

        coverAccessService.checkReadAccess(mediaAsset.getCover());

        return downloadObject(mediaAsset.getObjectKey());
    }

    public void uploadObject(
            String objectKey,
            InputStream inputStream,
            long fileSize,
            String contentType
    ) {
        try (inputStream) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectKey)
                            .stream(inputStream, fileSize, -1L)
                            .contentType(contentType)
                            .build()
            );
        } catch (Exception e) {
            throw new StorageException(
                    "STORAGE_UPLOAD_FAILED",
                    "Ошибка при загрузке объекта в MinIO",
                    e
            );
        }
    }

    public InputStream downloadObject(String objectKey) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectKey)
                            .build()
            );

        } catch (ErrorResponseException e) {
            if ("NoSuchKey".equals(e.errorResponse().code())) {
                throw new ResourceNotFoundException(
                        null,
                        "MEDIA_FILE_NOT_FOUND",
                        "Запрашиваемый медиафайл не найден"
                );
            }

            throw new StorageException(
                    "STORAGE_DOWNLOAD_FAILED",
                    "Ошибка при скачивании объекта из MinIO",
                    e
            );

        } catch (Exception e) {
            throw new StorageException(
                    "STORAGE_DOWNLOAD_FAILED",
                    "Ошибка при скачивании объекта из MinIO",
                    e
            );
        }
    }

    public void deleteHls(Long coverId, MediaType mediaType) {
        String mediaTypeString =
                mediaType.name().toLowerCase(Locale.ROOT);

        String hlsPrefix = "hls/"
                + mediaTypeString
                + "/"
                + coverId
                + "/";

        try {
            Iterable<Result<Item>> objects = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucketName)
                            .prefix(hlsPrefix)
                            .recursive(true)
                            .build()
            );

            for (Result<Item> result : objects) {
                String objectName = result.get().objectName();

                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectName)
                                .build()
                );
            }

        } catch (Exception e) {
            throw new StorageException(
                    "STORAGE_HLS_DELETE_FAILED",
                    "Ошибка при удалении HLS-файлов кавера",
                    e
            );
        }
    }

    public void delete(String objectKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectKey)
                            .build()
            );
        } catch (Exception e) {
            throw new StorageException(
                    "STORAGE_DELETE_FAILED",
                    "Ошибка при удалении объекта из MinIO",
                    e
            );
        }
    }

    private void validate(
            MultipartFile file,
            MediaType mediaType,
            String extension
    ) {

        if (extension.isEmpty()) {
            throw new IllegalArgumentException(
                    "Файл не имеет расширения"
            );
        }

        String mimeType = file.getContentType();
        if (mimeType == null || mimeType.isBlank()) {
            throw new IllegalArgumentException(
                    "Не удалось определить MIME-тип файла: " + mimeType
            );
        }

        mimeType = mimeType.toLowerCase(Locale.ROOT);

        boolean valid = switch (mediaType) {
            case AUDIO ->
                    MediaValidator.isSupportedAudioExtension(extension)
                            && MediaValidator.isSupportedAudioMime(mimeType);

            case VIDEO ->
                    MediaValidator.isSupportedVideoExtension(extension)
                            && mimeType.equals("video/mp4");

            case IMAGE ->
                    MediaValidator.isSupportedImageExtension(extension)
                            && MediaValidator.isSupportedImageMime(mimeType);
        };

        if (!valid) {
            throw new UnsupportedMediaTypeException(
                    "Недопустимое сочетание расширения и MIME-типа"
            );
        }
    }
}
