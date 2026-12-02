package com.group.cover_hub.service;

import com.group.cover_hub.model.dto.request.CoverCreateRequest;
import com.group.cover_hub.model.dto.response.CoverCreateResponse;
import com.group.cover_hub.model.entity.Category;
import com.group.cover_hub.model.entity.Cover;
import com.group.cover_hub.model.entity.OriginalTrack;
import com.group.cover_hub.model.entity.User;
import com.group.cover_hub.model.enums.CoverStatus;
import com.group.cover_hub.musicbrainz.service.OriginalTrackService;
import com.group.cover_hub.repository.CoverRepository;
import com.group.cover_hub.security.service.CurrentUserService;
import com.group.cover_hub.service.util.CrudLookupService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CoverService {
    private final CoverRepository coverRepository;
    private final CrudLookupService crudLookupService;
    private final CurrentUserService currentUserService;
    private final OriginalTrackService originalTrackService;

    @Transactional
    public CoverCreateResponse create(CoverCreateRequest request){
        User creator = currentUserService.getCurrentUser();
        OriginalTrack originalTrack = crudLookupService
                .findOriginalTrack(request.originalTrackId());

        Category category = crudLookupService
                .findCategory(request.categoryId());
        Cover cover = new Cover();

        cover.setTitle(request.title().strip());
        cover.setDescription(request.description());
        cover.setCreator(creator);
        cover.setOriginalSong(originalTrack);
        cover.setCategory(category);
        cover.setCreatedAt(LocalDateTime.now());
        cover.setYoutubeUrl(request.youtubeUrl());
        cover.setStatus(CoverStatus.DRAFT);

        Cover savedCover = coverRepository.save(cover);

        originalTrackService.markInUse(originalTrack);

        return new CoverCreateResponse(
                savedCover.getId(),
                savedCover.getTitle(),
                originalTrack.getId(),
                savedCover.getStatus(),
                savedCover.getCreatedAt()
        );
    }
}
