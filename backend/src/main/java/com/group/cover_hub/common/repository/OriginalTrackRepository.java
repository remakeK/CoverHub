package com.group.cover_hub.common.repository;

import com.group.cover_hub.common.model.entity.OriginalTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OriginalTrackRepository extends JpaRepository<OriginalTrack, Long> {
    boolean existsByArtistKeyAndNormalizedTitleAndDescriptionIsNotNull(String artistKey, String normalizedTitle);

    Optional<OriginalTrack> findByArtistKeyAndNormalizedTitle(
            String artistKey,
            String normalizedTitle
    );
}
