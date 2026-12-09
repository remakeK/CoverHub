package com.group.cover_hub.common.repository;

import com.group.cover_hub.common.model.entity.MediaAsset;
import com.group.cover_hub.common.model.enums.MediaStatus;
import com.group.cover_hub.common.model.enums.MediaType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;


@Repository
public interface MediaAssetRepository extends JpaRepository<MediaAsset, Long> {
    Optional<MediaAsset> findByCover_IdAndMediaType(
            Long coverId,
            MediaType mediaType
    );

    @Query("""
        SELECT m.mediaStatus
        FROM MediaAsset m
        WHERE m.cover.id = :coverId
        AND m.mediaType = :mediaType
        """)
    Optional<MediaStatus> findMediaStatus(
            @Param("coverId") Long coverId,
            @Param("mediaType") MediaType mediaType
    );

    boolean existsByCover_IdAndMediaType(
            Long coverId,
            MediaType mediaType
    );

    boolean existsByCover_Id(Long coverId);

    boolean existsByCover_IdAndMediaStatusNot(
            Long coverId,
            MediaStatus mediaStatus
    );

    boolean existsByCover_IdAndMediaStatusIn(
            Long coverId,
            Collection<MediaStatus> statuses
    );

    boolean existsByCover_IdAndMediaTypeIn(
            Long coverId,
            Collection<MediaType> mediaTypes
    );

    boolean existsByCover_IdAndMediaTypeInAndMediaStatusNot(
            Long coverId,
            Collection<MediaType> mediaTypes,
            MediaStatus mediaStatus
    );
}
