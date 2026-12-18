package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.exception.InvalidArgumentException;
import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.common.model.enums.SearchType;
import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.common.service.PageService;
import com.group.cover_hub.cover.dto.request.CoverFilterRequest;
import com.group.cover_hub.cover.dto.response.CoverCardResponse;
import com.group.cover_hub.cover.enums.CoverPeriod;
import com.group.cover_hub.cover.enums.CoverSortType;
import com.group.cover_hub.cover.enums.RatingFilterRequest;
import com.group.cover_hub.cover.utils.CoverMapper;
import com.group.cover_hub.cover.utils.CoverSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CoverSearchService {
    private final CoverRepository coverRepository;
    private final CoverStatisticsService coverStatisticsService;
    private final CoverMapper coverMapper;
    private final PageService pageService;

    @Transactional(readOnly = true)
    public PageResponse<CoverCardResponse> search(
            CoverFilterRequest filter,
            CoverSortType sortType,
            int page,
            int size
    ) {
        pageService.validate(page, size, SearchType.COVERS);
        Specification<Cover> specification = CoverSpecifications.published();

        if (filter.originalTrackId() != null) {
            specification = specification.and(
                    CoverSpecifications.hasOriginalTrackId(
                            filter.originalTrackId()
                    )
            );
        }

        if(filter.categoryIds() != null
        && !filter.categoryIds().isEmpty()) {
            specification = specification.and(
                    CoverSpecifications.hasCategories(
                            filter.categoryIds()
                    )
            );
        }

        LocalDateTime from = resolvePeriodStart(filter.coverPeriod());

        if(from != null){
            specification = specification.and(
                    CoverSpecifications.createdAfter(from)
            );
        }

        if(filter.query() != null && !filter.query().isBlank()){
            specification = specification.and(
                    CoverSpecifications.matchesQuery(filter.query())
            );
        }
        if (filter.ratingFilterRequest() != null
                && filter.ratingFilterRequest() != RatingFilterRequest.ALL) {

            specification = specification.and(
                    CoverSpecifications.hasRating(filter.ratingFilterRequest())
            );
        }

        if (filter.mediaTypes() != null && !filter.mediaTypes().isEmpty()) {
            if (filter.mediaTypes().contains(MediaType.IMAGE)) {
                throw new InvalidArgumentException(
                        "mediaTypes",
                        "INVALID_MEDIA_TYPE",
                        "Допустимые форматы каверов: AUDIO и VIDEO"
                );
            }

            specification = specification.and(
                    CoverSpecifications.hasMediaTypes(filter.mediaTypes())
            );
        }
        Pageable pageable = PageRequest.of(
                page,
                size,
                resolveSort(sortType)
        );

        Page<Cover> covers = coverRepository.findAll(specification, pageable);

        Map<Long, Boolean> ratings = coverStatisticsService.getRatingsByCovers(covers.getContent());

        Page<CoverCardResponse> responses = covers.map(cover ->
                coverMapper.toCoverCardResponse(
                        cover,
                        ratings.get(cover.getId())
                )
        );

        return pageService.createResponse(responses);
    }

    private LocalDateTime resolvePeriodStart(CoverPeriod period){
        if(period == null){
            return null;
        }

        LocalDateTime now = LocalDateTime.now();

        return switch (period){
            case ALL_TIME -> null;
            case TODAY -> now.toLocalDate().atStartOfDay();
            case WEEK -> now.minusWeeks(1);
            case MONTH -> now.minusMonths(1);
            case YEAR -> now.minusYears(1);
        };
    }

    private Sort resolveSort(CoverSortType sortType) {
        return switch (sortType) {
            case NEWEST ->
                    Sort.by("createdAt", "id").descending();

            case VIEWS ->
                    Sort.by("views", "id").descending();

            case LIKES ->
                    Sort.by("likes", "id").descending();

            case POPULAR ->
                    Sort.by("popularity", "id").descending();
        };
    }
}
