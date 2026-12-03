package com.group.cover_hub.repository;

import com.group.cover_hub.model.entity.OriginalTrack;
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
