package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.common.model.enums.SearchType;
import com.group.cover_hub.common.service.PageService;
import com.group.cover_hub.media.cover.CoverMediaService;
import com.group.cover_hub.cover.dto.response.CoverCardResponse;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.musicbrainz.service.OriginalTrackService;
import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.security.service.CurrentUserService;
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
    private final CoverMapper coverMapper;
    private final PageService pageService;

    public List<CoverCardResponse> getMyCovers(){
        Long currentUserId = currentUserService.getCurrentUserId();

        return coverRepository.findAllByCreator_IdOrderByCreatedAtDesc(currentUserId)
                .stream()
                .map(coverMapper::toCoverCardResponse)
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

    public Long getAllViews(Long userId){
        return coverRepository.sumViewsByCreatorIdAndStatus(userId, CoverStatus.PUBLISHED);
    }

    public Long getAllLikes(Long userId){
        return coverRepository.countLikesByCreatorIdAndStatus(userId, CoverStatus.PUBLISHED);
    }

}
