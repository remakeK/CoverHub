package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.exception.InvalidArgumentException;
import com.group.cover_hub.common.exception.ResourceAlreadyExistsException;
import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.common.model.entity.*;
import com.group.cover_hub.common.model.enums.OriginalTrackStatus;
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
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CoverService {
    private final CoverRepository coverRepository;
    private final CurrentUserService currentUserService;
    private final CrudLookupService crudLookupService;
    private final CoverStatusService coverStatusService;
    private final CoverStatisticsService coverStatisticsService;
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

        Map<Long, Boolean> ratings = coverStatisticsService
                .getRatingsByCovers(covers.getContent());

        Page<CoverCardResponse> cards = covers.map(cover ->
                coverMapper.toCoverCardResponse(
                        cover,
                        ratings.get(cover.getId())
                )
        );

        return pageService.createResponse(cards);
    }

    public Long countPublishedCoversByUserId(Long userId){
        return coverRepository.countByCreator_IdAndStatus(userId, CoverStatus.PUBLISHED);
    }

    @Transactional(readOnly = true)
    public CoverDetailsResponse getPublishedCover(Long coverId) {
        Cover cover = crudLookupService.findCover(coverId);

        coverStatusService.checkIfPublished(cover);

        RatingResponse ratingResponse = coverStatisticsService.getRatingByCover(cover);

        return coverMapper.toCoverDetailsResponse(cover, ratingResponse.currentUserRating());
    }

    @Transactional
    public CoverUpdateResponse updateCoverInfo(
            Long coverId,
            CoverUpdateRequest request
    ) {
        Cover cover = crudLookupService.findCoverForUpdate(coverId);

        coverAccessService.checkOwnershipOrAdmin(cover);

        String title = cover.getTitle();
        OriginalTrack originalTrack = cover.getOriginalTrack();

        if (request.title() != null) {
            title = request.title().strip();

            if (title.isBlank()) {
                throw new InvalidArgumentException(
                        "title",
                        "TITLE_REQUIRED",
                        "Название кавера не может быть пустым"
                );
            }
        }

        if (request.originalTrackId() != null) {
            originalTrack = crudLookupService.findOriginalTrack(
                    request.originalTrackId()
            );
        }

        if (coverRepository.existsByTitleAndOriginalTrack_IdAndCreator_IdAndIdNot(
                title,
                originalTrack.getId(),
                cover.getCreator().getId(),
                cover.getId()
        )) {
            throw new ResourceAlreadyExistsException(
                    "title",
                    "COVER_ALREADY_EXISTS",
                    "У вас уже есть кавер с таким названием на этот трек"
            );
        }

        OriginalTrack previousOriginalTrack = cover.getOriginalTrack();
        boolean originalTrackChanged = !previousOriginalTrack.getId()
                .equals(originalTrack.getId());

        cover.setTitle(title);
        cover.setOriginalTrack(originalTrack);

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

        if (originalTrackChanged) {
            originalTrack.setStatus(OriginalTrackStatus.INUSE);

            if (!coverRepository.existsByOriginalTrack_Id(
                    previousOriginalTrack.getId()
            )) {
                previousOriginalTrack.setStatus(OriginalTrackStatus.EMPTY);
            }
        }

        return coverMapper.toCoverUpdateResponse(cover);
    }
}
