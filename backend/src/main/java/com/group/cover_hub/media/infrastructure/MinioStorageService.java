package com.group.cover_hub.media.infrastructure;

import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.exception.StorageException;
import com.group.cover_hub.model.enums.*;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class MinioStorageService {
    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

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

    public void deleteByPrefix(String prefix) {
        if (prefix == null
                || prefix.isBlank()
                || !prefix.endsWith("/")) {

            throw new IllegalArgumentException(
                    "Некорректный префикс удаления"
            );
        }

        try {
            Iterable<Result<Item>> objects = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucketName)
                            .prefix(prefix)
                            .recursive(true)
                            .build()
            );

            for (Result<Item> result : objects) {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucketName)
                                .object(result.get().objectName())
                                .build()
                );
            }

        } catch (Exception e) {
            throw new StorageException(
                    "STORAGE_PREFIX_DELETE_FAILED",
                    "Ошибка при удалении объектов из MinIO",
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
}
