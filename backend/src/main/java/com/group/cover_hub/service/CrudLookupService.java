package com.group.cover_hub.service;

import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.model.entity.*;
import com.group.cover_hub.repository.*;
import com.group.cover_hub.model.enums.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CrudLookupService {
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final OriginalTrackRepository originalTrackRepository;
    private final CoverRepository coverRepository;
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