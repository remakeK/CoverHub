package com.group.cover_hub.repository;

import com.group.cover_hub.model.entity.OriginalArtist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OriginalArtistRepository extends JpaRepository<OriginalArtist, Long> {
    Optional<OriginalArtist> findByMusicBrainzId(UUID musicBrainzId);
}
