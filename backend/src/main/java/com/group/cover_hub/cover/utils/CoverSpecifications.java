package com.group.cover_hub.cover.utils;

import com.group.cover_hub.common.model.entity.*;
import com.group.cover_hub.common.model.enums.CoverStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import com.group.cover_hub.cover.enums.RatingFilterRequest;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CoverSpecifications {
    public static Specification<Cover> published(){
        return ((root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("status"),
                        CoverStatus.PUBLISHED
                ));
    }

    public static Specification<Cover> matchesQuery(String text) {
        String[] words = text.strip()
                .toLowerCase(Locale.ROOT)
                .split("\\s+");

        return (root, query, cb) -> {
            Join<Cover, User> creator =
                    root.join("creator", JoinType.LEFT);

            Join<Cover, OriginalTrack> originalTrack =
                    root.join("originalTrack", JoinType.LEFT);

            List<Predicate> predicates = new ArrayList<>();
            for (String word : words) {

                String pattern = "%" + prepareQuery(word) + "%";

                Subquery<Integer> artistMatch = query.subquery(Integer.class);
                Join<OriginalTrack, OriginalArtist> artist = artistMatch.correlate(originalTrack)
                        .join("originalArtists");
                artistMatch.select(cb.literal(1)).where(
                        cb.like(cb.lower(artist.get("name")), pattern, '\\')
                );

                Predicate predicate = cb.or(
                        cb.like(
                                cb.lower(root.<String>get("title")),
                                pattern, '\\'
                        ),
                        cb.like(
                                cb.lower(creator.<String>get("name")),
                                pattern, '\\'
                        ),
                        cb.like(
                                cb.lower(originalTrack.<String>get("title")),
                                pattern, '\\'
                        ),
                        cb.exists(artistMatch)
                );

                predicates.add(predicate);
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    public static Specification<Cover> hasMediaTypes(
            Set<MediaType> mediaTypes
    ) {
        return (root, query, cb) -> {
            Subquery<Integer> subquery =
                    query.subquery(Integer.class);

            Root<MediaAsset> media =
                    subquery.from(MediaAsset.class);

            subquery.select(cb.literal(1));

            subquery.where(cb.equal(media.get("cover"), root),
                    media.get("mediaType").in(mediaTypes));

            Predicate hasMedia = cb.exists(subquery);

            if (mediaTypes.contains(MediaType.VIDEO)){
                return cb.or(
                        hasMedia,
                        cb.isNotNull(root.get("youtubeUrl"))
                );
            }

            return hasMedia;
        };
    }

    public static Specification<Cover> hasRating(
            RatingFilterRequest ratingFilter
    ) {
        return (root, query, cb) -> switch (ratingFilter) {
            case POSITIVE -> cb.greaterThan(
                    root.<Long>get("likes"),
                    root.<Long>get("dislikes")
            );

            case NEGATIVE -> cb.lessThan(
                    root.<Long>get("likes"),
                    root.<Long>get("dislikes")
            );

            case ALL -> cb.conjunction();
        };
    }

    public static Specification<Cover> hasCategories(
            Set<Long> categoryIds
    ) {
        return (root, query, cb) ->
                root.get("category")
                        .get("id")
                        .in(categoryIds);
    }

    public static Specification<Cover> hasOriginalTrackId(
            Long originalTrackId
    ) {
        return (root, query, cb) -> cb.equal(
                root.get("originalTrack").get("id"),
                originalTrackId
        );
    }

    public static Specification<Cover> createdAfter(
            LocalDateTime from
    ) {
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.<LocalDateTime>get("createdAt"),
                        from
                );
    }

    private static String prepareQuery(String input) {
        return input.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

}
