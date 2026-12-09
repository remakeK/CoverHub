package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.exception.ResourceAlreadyExistsException;
import com.group.cover_hub.common.exception.ResourceConflictException;
import com.group.cover_hub.media.cover.CoverMediaService;
import com.group.cover_hub.media.util.YoutubeUrlValidator;
import com.group.cover_hub.cover.dto.request.CoverCreateRequest;
import com.group.cover_hub.cover.dto.response.CoverCreateResponse;
import com.group.cover_hub.cover.dto.response.MyCoverResponse;
import com.group.cover_hub.common.model.entity.Category;
import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.entity.OriginalTrack;
import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.model.enums.OriginalTrackStatus;
import com.group.cover_hub.musicbrainz.service.OriginalTrackService;
import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.security.service.CoverAccessService;
import com.group.cover_hub.security.service.CurrentUserService;
import com.group.cover_hub.common.service.CrudLookupService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CoverService {
    private final CoverRepository coverRepository;
    private final CrudLookupService crudLookupService;
    private final CurrentUserService currentUserService;
    private final OriginalTrackService originalTrackService;
    private final CoverAccessService coverAccessService;
    private final CoverMediaService coverMediaService;
    private final CoverMapper coverMapper;

    @Transactional
    public CoverCreateResponse create(CoverCreateRequest request){
        User creator = currentUserService.getCurrentUser();
        String title = request.title().strip();

        OriginalTrack originalTrack = crudLookupService
                .findOriginalTrack(request.originalTrackId());

        Category category = crudLookupService
                .findCategory(request.categoryId());

        if (checkIfExists(title, originalTrack, creator.getId())) {
            throw new ResourceAlreadyExistsException(
                    "title",
                    "COVER_ALREADY_EXISTS",
                    "У вас уже есть кавер с таким названием на этот трек"
            );
        }

        Cover cover = new Cover();

        cover.setTitle(title);
        cover.setDescription(request.description());
        cover.setCreator(creator);
        cover.setOriginalTrack(originalTrack);
        cover.setCategory(category);
        cover.setCreatedAt(LocalDateTime.now());
        cover.setStatus(CoverStatus.DRAFT);

        String youtubeUrl = request.youtubeUrl();

        if (youtubeUrl != null && !youtubeUrl.isBlank()) {
            youtubeUrl = youtubeUrl.strip();
            YoutubeUrlValidator.validate(youtubeUrl);

            cover.setYoutubeUrl(youtubeUrl);
            cover.setStatus(CoverStatus.UPLOADED);
        }

        Cover savedCover = coverRepository.save(cover);

        originalTrackService.markInUse(originalTrack);

        return coverMapper.toCoverCreateResponse(savedCover);
    }

    public List<MyCoverResponse> getMyCovers(){
        Long currentUserId = currentUserService.getCurrentUserId();

        return coverRepository.findAllByCreator_IdOrderByCreatedAtDesc(currentUserId)
                .stream()
                .map(coverMapper::toMyCoverResponse)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long coverId){

        Cover cover = crudLookupService.findCover(coverId);
        coverAccessService.checkOwnershipOrAdmin(cover);

        if (coverMediaService.hasActiveProcessing(coverId)) {
            throw new ResourceConflictException(
                    "MEDIA_PROCESSING_ACTIVE",
                    "Нельзя удалять кавер во время обработки медиа"
            );
        }

        OriginalTrack originalTrack = cover.getOriginalTrack();

        coverMediaService.deleteAllByCover(cover);

        coverRepository.delete(cover);
        coverRepository.flush();

        if (!coverRepository.existsByOriginalTrack_Id(
                originalTrack.getId()
        )) {
            originalTrack.setStatus(OriginalTrackStatus.EMPTY);
        }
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

    private boolean checkIfExists(
            String title,
            OriginalTrack originalTrack,
            Long currentUserId){
        return coverRepository.existsByTitleAndOriginalTrack_IdAndCreator_Id(
                title,
                originalTrack.getId(),
                currentUserId
        );
    }
}
