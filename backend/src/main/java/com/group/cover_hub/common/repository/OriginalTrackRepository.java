package com.group.cover_hub.common.repository;

import com.group.cover_hub.common.model.entity.OriginalTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OriginalTrackRepository extends JpaRepository<OriginalTrack, Long> {
    Optional<OriginalTrack> findByOriginalArtist_MusicBrainzIdAndNormalizedTitle(
            UUID musicBrainzId,
            String normalizedTitle
    );
}
