package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.common.model.entity.Rating;
import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.common.model.entity.Category;
import com.group.cover_hub.common.model.enums.SearchType;
import com.group.cover_hub.common.repository.RatingRepository;
import com.group.cover_hub.common.service.PageService;
import com.group.cover_hub.cover.dto.response.RatingResponse;
import com.group.cover_hub.cover.utils.CoverMapper;
import com.group.cover_hub.cover.dto.response.CoverCardResponse;
import com.group.cover_hub.cover.dto.response.CoverDetailsResponse;
import com.group.cover_hub.cover.dto.response.MyCoverResponse;
import com.group.cover_hub.common.model.entity.Cover;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CoverService {
    private final CoverRepository coverRepository;
    private final CurrentUserService currentUserService;
    private final CrudLookupService crudLookupService;
    private final CoverStatusService coverStatusService;
    private final RatingRepository ratingRepository;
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
    public long increaseView(Long coverId) {
        Cover cover = crudLookupService.findCoverForUpdate(coverId);

        coverStatusService.checkIfPublished(cover);

        cover.setViews(cover.getViews() + 1);

        return cover.getViews();
    }

    @Transactional
    public void updateCategory(Long coverId, Long categoryId) {
        Cover cover = crudLookupService.findCover(coverId);
        coverAccessService.checkOwnershipOrAdmin(cover);

        Category category = crudLookupService.findCategory(categoryId);
        cover.setCategory(category);
    }

    @Transactional
    public RatingResponse setRating(Long coverId, boolean rating){
        Cover cover = crudLookupService.findCoverForUpdate(coverId);
        coverStatusService.checkIfPublished(cover);

        User user = currentUserService.getCurrentUser();

        Optional<Rating> existingRating =
                ratingRepository.findByCover_IdAndUser_Id(
                        coverId,
                        user.getId()
                );

        if(existingRating.isEmpty()){
            Rating newRating = new Rating();

            newRating.setCover(cover);
            newRating.setUser(user);
            newRating.setRating(rating);

            ratingRepository.save(newRating);

            incrementRating(cover, rating);
        } else {
            Rating currentRating = existingRating.get();

            if (currentRating.isRating() != rating) {
                decrementRating(cover, currentRating.isRating());
                incrementRating(cover, rating);

                currentRating.setRating(rating);
            }
        }

        return new RatingResponse(
                cover.getLikes(),
                cover.getDislikes(),
                rating
        );
    }

    @Transactional
    public RatingResponse deleteRating(Long coverId) {
        Cover cover = crudLookupService.findCoverForUpdate(coverId);

        coverStatusService.checkIfPublished(cover);

        Long userId = currentUserService.getCurrentUserId();

        Optional<Rating> existingRating =
                ratingRepository.findByCover_IdAndUser_Id(
                        coverId,
                        userId
                );

        if (existingRating.isPresent()) {
            Rating rating = existingRating.get();

            decrementRating(cover, rating.isRating());

            ratingRepository.delete(rating);
        }

        return new RatingResponse(
                cover.getLikes(),
                cover.getDislikes(),
                null
        );
    }

    public Long getAllViews(Long userId){
        return coverRepository.sumViewsByCreatorIdAndStatus(userId, CoverStatus.PUBLISHED);
    }

    public Long getAllLikes(Long userId){
        return coverRepository.countLikesByCreatorIdAndStatus(userId, CoverStatus.PUBLISHED);
    }

    private void incrementRating(Cover cover, boolean rating){
        if(rating){
            cover.setLikes(cover.getLikes() + 1);
        } else{
            cover.setDislikes(cover.getDislikes() + 1);
        }
    }
    private void decrementRating(Cover cover, boolean rating){
        if(rating){
            cover.setLikes(cover.getLikes() - 1);
        } else{
            cover.setDislikes(cover.getDislikes() - 1);
        }
    }
}
