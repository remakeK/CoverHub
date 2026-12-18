package com.group.cover_hub.common.repository;

import com.group.cover_hub.common.model.entity.Cover;
import com.group.cover_hub.common.model.enums.CoverStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CoverRepository extends
        JpaRepository<Cover, Long>,
        JpaSpecificationExecutor<Cover> {
    boolean existsByTitleAndOriginalTrack_IdAndCreator_Id(
            String title,
            Long originalTrackId,
            Long creatorId
    );

    boolean existsByTitleAndOriginalTrack_IdAndCreator_IdAndIdNot(
            String title,
            Long originalTrackId,
            Long creatorId,
            Long coverId
    );

    boolean existsByOriginalTrack_Id(Long originalTrackId);

    long countByCreator_IdAndStatus(Long userId, CoverStatus status);

    @Query("""
    SELECT COUNT(r)
    FROM Rating r
    WHERE r.cover.creator.id = :userId
    AND r.cover.status = :status
    AND r.rating = true
    """)
    long countLikesByCreatorIdAndStatus(
            @Param("userId") Long userId,
            @Param("status") CoverStatus status
    );

    @Query("""
    SELECT COALESCE(SUM(c.views), 0)
    FROM Cover c
    WHERE c.creator.id = :userId
    AND c.status = :status
    """)
    long sumViewsByCreatorIdAndStatus(
            @Param("userId") Long userId,
            @Param("status") CoverStatus status
    );

    Page<Cover> findAllByCreator_IdAndStatus(Long userId, CoverStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "mediaAssets")
    List<Cover> findAllByCreator_IdOrderByCreatedAtDesc(Long creatorId);

    @Modifying
    @Query("""
        UPDATE Cover c
        SET c.views = c.views + 1
        WHERE c.id = :coverId
        AND c.status = :status
        """)
    int incrementViews(
            @Param("coverId") Long coverId,
            @Param("status") CoverStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM Cover c
        WHERE c.id = :coverId
        """)
    Optional<Cover> findByIdForUpdate(
            @Param("coverId") Long coverId
    );
}
