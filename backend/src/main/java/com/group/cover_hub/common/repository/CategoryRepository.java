package com.group.cover_hub.common.repository;

import com.group.cover_hub.common.model.entity.Category;
import com.group.cover_hub.common.model.enums.CategoryTitle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByCategoryTitle(CategoryTitle categoryTitle);
    Optional<Category> findByCategoryTitle(CategoryTitle categoryTitle);
}
