package com.group.cover_hub.media.user;

import com.group.cover_hub.common.exception.ResourceNotFoundException;
import com.group.cover_hub.common.exception.StorageException;
import com.group.cover_hub.media.infrastructure.ImageProcessingService;
import com.group.cover_hub.media.infrastructure.MinioStorageService;
import com.group.cover_hub.media.infrastructure.TemporaryFileService;
import com.group.cover_hub.media.util.MediaObjectKeys;
import com.group.cover_hub.media.util.MediaValidator;
import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.common.model.enums.ProcessingType;
import com.group.cover_hub.security.service.CurrentUserService;
import com.group.cover_hub.common.service.CrudLookupService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserAvatarService {
    private final CurrentUserService currentUserService;
    private final CrudLookupService crudLookupService;
    private final MinioStorageService minioStorageService;
    private final ImageProcessingService imageProcessingService;
    private final TemporaryFileService temporaryFileService;

    private static final int MAX_AVATAR_SIZE_MB = 50;

    private static final long MAX_AVATAR_SIZE =
            MAX_AVATAR_SIZE_MB * 1024L * 1024;

    @Transactional
    public void uploadAvatar(MultipartFile file) {

        Long userId = currentUserService.getCurrentUserId();

        validateAvatar(file);

        String newObjectKey = MediaObjectKeys.userAvatar(userId);

        Path workDirectory = null;
        String oldObjectKey;

        try {
            workDirectory = temporaryFileService
                    .createWorkDirectory("avatar-" + userId + "-");

            Path inputPath = temporaryFileService.saveToFile(
                    file,
                    workDirectory.resolve("input")
            );

            imageProcessingService.processAndUpload(
                    inputPath,
                    workDirectory,
                    ProcessingType.USER_AVATAR,
                    newObjectKey
            );

            oldObjectKey = updateAvatarKey(userId, newObjectKey);

        } catch (InterruptedException e) {

            deleteObjectSafely(newObjectKey);

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Обработка аватарки была прервана",
                    e
            );

        } catch (IOException e) {

            deleteObjectSafely(newObjectKey);

            throw new StorageException(
                    "AVATAR_PROCESSING_FAILED",
                    "Не удалось обработать фотографию пользователя",
                    e
            );

        } catch (RuntimeException e) {

            deleteObjectSafely(newObjectKey);

            throw e;

        } finally {

            temporaryFileService.deleteDirectory(workDirectory);
        }

        deleteObjectSafely(oldObjectKey);
    }

    public InputStream getAvatar(Long userId){
        User user = crudLookupService.findUser(userId);
        String objectKey = user.getPhotoObjectKey();

        if(objectKey == null || objectKey.isBlank()){
            throw new ResourceNotFoundException(
                    null,
                    "AVATAR_NOT_FOUND",
                    "Фотография пользователя не найдена"
            );
        }
        return minioStorageService.downloadObject(objectKey);
    }

    @Transactional
    public void deleteAvatar(){
        Long userId = currentUserService.getCurrentUserId();

        String oldObjectKey = updateAvatarKey(userId, null);

        deleteObjectSafely(oldObjectKey);
    }

    private void validateAvatar(MultipartFile file){
        if (file == null || file.isEmpty()){
            throw new IllegalArgumentException("Пустой файл");
        }

        if (file.getSize() > MAX_AVATAR_SIZE){
            throw new IllegalArgumentException(
                    "Размер файла не должен превышать " + MAX_AVATAR_SIZE_MB+ " МБ"
            );
        }

        String extension = MediaValidator.getExtension(file.getOriginalFilename());

        MediaValidator.validate(file, MediaType.IMAGE, extension);
    }

    private void deleteObjectSafely(String objectKey){
        if (objectKey == null || objectKey.isBlank()){
            return;
        }

        try {
            minioStorageService.delete(objectKey);
        } catch (StorageException e){
            log.error(
                    "Не удалось удалить объект {}", objectKey, e
            );
        }
    }

    private String updateAvatarKey(
            Long userId,
            String newObjectKey
    ) {
        User user = crudLookupService.findUser(userId);
        String oldObjectKey = user.getPhotoObjectKey();

        user.setPhotoObjectKey(newObjectKey);
        return oldObjectKey;
    }
}
