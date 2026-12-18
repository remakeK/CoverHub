package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.exception.InvalidArgumentException;
import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.common.model.entity.*;
import com.group.cover_hub.common.model.enums.SearchType;
import com.group.cover_hub.common.service.PageService;
import com.group.cover_hub.cover.dto.request.CoverUpdateRequest;
import com.group.cover_hub.cover.dto.response.*;
import com.group.cover_hub.cover.utils.CoverMapper;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.security.service.CurrentUserService;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.common.service.CrudLookupService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CoverService {
    private final CoverRepository coverRepository;
    private final CurrentUserService currentUserService;
    private final CrudLookupService crudLookupService;
    private final CoverStatusService coverStatusService;
    private final CoverMapper coverMapper;
    private final PageService pageService;
    private final CoverAccessService coverAccessService;

    @Transactional(readOnly = true)
    public List<MyCoverResponse> getMyCovers() {
        Long currentUserId = currentUserService.getCurrentUserId();

        return coverRepository.findAllByCreator_IdOrderByCreatedAtDesc(currentUserId)
                .stream()
                .map(coverMapper::toMyCoverResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<CoverCardResponse> getPublishedCovers(
            Long userId,
            int page,
            int size
    ){
        pageService.validate(page, size, SearchType.COVERS);
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt", "id").descending()
        );

        Page<Cover> covers = coverRepository.findAllByCreator_IdAndStatus(
                userId,
                CoverStatus.PUBLISHED,
                pageable
        );

        Page<CoverCardResponse> cards = covers.map(coverMapper::toCoverCardResponse);

        return pageService.createResponse(cards);
    }

    public Long countPublishedCoversByUserId(Long userId){
        return coverRepository.countByCreator_IdAndStatus(userId, CoverStatus.PUBLISHED);
    }

    @Transactional(readOnly = true)
    public CoverDetailsResponse getPublishedCover(Long coverId) {
        Cover cover = crudLookupService.findCover(coverId);

        coverStatusService.checkIfPublished(cover);

        return coverMapper.toCoverDetailsResponse(cover);
    }

    @Transactional
    public CoverUpdateResponse updateCoverInfo(
            Long coverId,
            CoverUpdateRequest request
    ) {
        Cover cover = crudLookupService.findCoverForUpdate(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        if (request.title() != null) {
            String title = request.title().strip();

            if (title.isBlank()) {
                throw new InvalidArgumentException(
                        "title",
                        "TITLE_REQUIRED",
                        "Название кавера не может быть пустым"
                );
            }

            cover.setTitle(title);
        }

        if (request.description() != null) {
            String description = request.description().strip();

            cover.setDescription(
                    description.isEmpty() ? null : description
            );
        }

        if (request.categoryId() != null) {
            Category category = crudLookupService.findCategory(
                    request.categoryId()
            );

            cover.setCategory(category);
        }

        if (request.originalTrackId() != null) {
            OriginalTrack originalTrack = crudLookupService.findOriginalTrack(
                    request.originalTrackId()
            );

            cover.setOriginalTrack(originalTrack);
        }

        return coverMapper.toCoverUpdateResponse(cover);
    }
}
