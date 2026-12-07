package com.group.cover_hub.repository;

import com.group.cover_hub.model.entity.Cover;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoverRepository extends JpaRepository<Cover, Long> {
    boolean existsByTitleAndOriginalTrack_IdAndCreator_Id(
            String title,
            Long originalTrackId,
            Long creatorId
    );

    boolean existsByOriginalTrack_Id(Long originalTrackId);

    @EntityGraph(attributePaths = "mediaAssets")
    List<Cover> findAllByCreator_IdOrderByCreatedAtDesc(Long creatorId);
}
