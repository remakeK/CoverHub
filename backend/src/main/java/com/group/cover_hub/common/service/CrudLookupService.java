package com.group.cover_hub.common.service;

import com.group.cover_hub.common.exception.ResourceNotFoundException;
import com.group.cover_hub.common.model.entity.*;
import com.group.cover_hub.common.repository.*;
import com.group.cover_hub.common.model.enums.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CrudLookupService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final OriginalTrackRepository originalTrackRepository;
    private final CoverRepository coverRepository;
    private final CommentRepository commentRepository;
    private final MediaAssetRepository mediaAssetRepository;

    public User findUser(Long id) {
        return userRepository
                .findById(id)
                .orElseThrow(() -> notFound("Пользователь", id));
    }

    public Category findCategory(Long id) {
        return categoryRepository
                .findById(id)
                .orElseThrow(() -> notFound("Категория", id));
    }

    public Cover findCover(Long id) {
        return coverRepository
                .findById(id)
                .orElseThrow(() -> notFound("Кавер", id));
    }

    public Cover findCoverForUpdate(Long coverId) {
        return coverRepository.findByIdForUpdate(coverId)
                .orElseThrow(() -> notFound("Кавер", coverId));
    }

    public Comment findComment(Long coverId, Long commentId) {
        return commentRepository.findByIdAndCover_Id(commentId, coverId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "commentId", "COMMENT_NOT_FOUND", "Комментарий не найден"
                ));
    }

    public OriginalTrack findOriginalTrack(Long id) {
        return originalTrackRepository
                .findById(id)
                .orElseThrow(() -> notFound("Оригинальный трек", id));
    }


    public MediaAsset findMediaAssetByCoverIdAndMediaType(
            Long coverId,
            MediaType mediaType
    ) {
        return mediaAssetRepository
                .findByCover_IdAndMediaType(coverId, mediaType)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Медиа типа " + mediaType
                                + " для кавера с id " + coverId
                                + " не найдено"
                ));
    }

    private ResourceNotFoundException notFound(String resource, Long id) {
        return new ResourceNotFoundException(
                resource + " с id " + id + " — ресурс не найден"
        );
    }
}
