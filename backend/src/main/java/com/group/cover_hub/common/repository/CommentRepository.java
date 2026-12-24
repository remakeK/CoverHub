package com.group.cover_hub.common.repository;

import com.group.cover_hub.common.model.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findAllByCover_Id(Long coverId, Pageable pageable);

    Optional<Comment> findByIdAndCover_Id(Long id, Long coverId);
}
