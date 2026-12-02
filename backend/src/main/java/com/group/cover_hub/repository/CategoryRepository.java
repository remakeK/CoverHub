package com.group.cover_hub.repository;

import com.group.cover_hub.model.entity.Category;
import com.group.cover_hub.model.enums.CategoryTitle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByCategoryTitle(CategoryTitle categoryTitle);
    Optional<Category> findByCategoryTitle(CategoryTitle categoryTitle);
}
