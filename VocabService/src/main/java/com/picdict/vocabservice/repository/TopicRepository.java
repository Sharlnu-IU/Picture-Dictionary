package com.picdict.vocabservice.repository;

import com.picdict.vocabservice.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
    
    /**
     * Find all topics belonging to a specific category
     * @param categoryId The category ID
     * @return List of topics
     */
    List<Topic> findByCategoryId(Long categoryId);
    
    /**
     * Find topics by category ID with eager loading of category
     * @param categoryId The category ID
     * @return List of topics with category loaded
     */
    @Query("SELECT t FROM Topic t JOIN FETCH t.category WHERE t.category.id = :categoryId")
    List<Topic> findByCategoryIdWithCategory(@Param("categoryId") Long categoryId);
}
