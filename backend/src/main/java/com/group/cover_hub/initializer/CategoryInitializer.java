package com.group.cover_hub.initializer;

import com.group.cover_hub.common.model.entity.Category;
import com.group.cover_hub.common.model.enums.CategoryTitle;
import com.group.cover_hub.common.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CategoryInitializer implements CommandLineRunner {
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public void run(String... args){
        for (CategoryTitle title : CategoryTitle.values()){
            if (!categoryRepository.existsByCategoryTitle(title)){
                Category category = new Category();
                category.setCategoryTitle(title);

                categoryRepository.save(category);

                log.info("Создана категория: {}", title);
            }
        }
    }
}
