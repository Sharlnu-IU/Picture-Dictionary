package com.picdict.vocabservice.repository;

import com.picdict.vocabservice.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Find a category by its name
     * @param name The category name
     * @return Optional containing the category if found
     */
    Optional<Category> findByName(String name);
}
