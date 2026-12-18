package com.group.cover_hub.common.repository;

import com.group.cover_hub.common.model.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    Optional<Rating> findByCover_IdAndUser_Id(
            Long coverId,
            Long userId
    );

    List<Rating> findAllByCover_IdInAndUser_Id(
            Collection<Long> coverIds,
            Long userId
    );
}
