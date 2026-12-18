package com.group.cover_hub.cover.service;

import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.entity.Rating;
import com.group.cover_hub.common.model.entity.User;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.common.repository.RatingRepository;
import com.group.cover_hub.common.service.CrudLookupService;
import com.group.cover_hub.cover.dto.response.RatingResponse;
import com.group.cover_hub.security.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoverStatisticsService {
    private final CrudLookupService crudLookupService;
    private final CoverStatusService coverStatusService;
    private final CurrentUserService currentUserService;
    private final RatingRepository ratingRepository;
    private final CoverRepository coverRepository;

    @Transactional
    public long increaseView(Long coverId) {
        Cover cover = crudLookupService.findCoverForUpdate(coverId);

        coverStatusService.checkIfPublished(cover);

        cover.setViews(cover.getViews() + 1);

        return cover.getViews();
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

    @Transactional(readOnly = true)
    public RatingResponse getRatingByCover(Cover cover){
        coverStatusService.checkIfPublished(cover);

        Boolean currentUserRating = currentUserService.findCurrentUserId()
                .flatMap(userId -> ratingRepository.findByCover_IdAndUser_Id(
                        cover.getId(), userId
                ))
                .map(Rating::isRating)
                .orElse(null);

        return new RatingResponse(
                cover.getLikes(),
                cover.getDislikes(),
                currentUserRating
        );
    }

    @Transactional(readOnly = true)
    public Map<Long, Boolean> getRatingsByCovers(Collection<Cover> covers) {
        if (covers.isEmpty()) {
            return Map.of();
        }

        Optional<Long> currentUserId = currentUserService.findCurrentUserId();
        if (currentUserId.isEmpty()) {
            return Map.of();
        }

        List<Long> coverIds = covers.stream()
                .map(Cover::getId)
                .toList();

        return ratingRepository.findAllByCover_IdInAndUser_Id(
                        coverIds,
                        currentUserId.get()
                )
                .stream()
                .collect(Collectors.toMap(
                        rating -> rating.getCover().getId(),
                        Rating::isRating
                ));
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
