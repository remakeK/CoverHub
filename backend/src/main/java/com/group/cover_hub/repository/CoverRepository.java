package com.group.cover_hub.repository;

import com.group.cover_hub.model.entity.Cover;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoverRepository extends JpaRepository<Cover, Long> {
    boolean existsByTitleAndOriginalTrack_IdAndCreator_Id(
            String title,
            Long originalTrackId,
            Long creatorId
    );

    boolean existsByOriginalTrack_Id(Long originalTrackId);
}
