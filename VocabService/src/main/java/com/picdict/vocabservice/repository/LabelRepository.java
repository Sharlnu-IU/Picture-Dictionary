package com.picdict.vocabservice.repository;

import com.picdict.vocabservice.entity.Label;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabelRepository extends JpaRepository<Label, Long> {

    /**
     * Find all labels for a specific topic
     * 
     * @param topicId The topic ID
     * @return List of labels
     */
    List<Label> findByTopicId(Long topicId);

    /**
     * Find all labels for a specific category
     * 
     * @param categoryId The category ID
     * @return List of labels
     */
    List<Label> findByCategoryId(Long categoryId);

    /**
     * Find labels by topic with vocabulary and translations for a specific language
     * This is the MOST IMPORTANT query - it gets everything needed to display
     * labels
     * 
     * @param topicId      The topic ID
     * @param languageCode The language code (e.g., "ar", "fa")
     * @return List of labels with all related data loaded
     */
    @Query("SELECT DISTINCT l FROM Label l " +
            "JOIN FETCH l.vocabulary v " +
            "LEFT JOIN FETCH v.translations t " +
            "LEFT JOIN FETCH t.language lang " +
            "WHERE l.topic.id = :topicId AND lang.code = :languageCode")
    List<Label> findByTopicIdWithTranslations(
            @Param("topicId") Long topicId,
            @Param("languageCode") String languageCode);

    /**
     * Find a label by ID with all related data eagerly loaded
     * 
     * @param id           The label ID
     * @param languageCode The language code
     * @return Optional containing the label with all data
     */
    @Query("SELECT l FROM Label l " +
            "JOIN FETCH l.vocabulary v " +
            "JOIN FETCH l.topic t " +
            "JOIN FETCH l.category c " +
            "LEFT JOIN FETCH v.translations tr " +
            "LEFT JOIN FETCH tr.language lang " +
            "WHERE l.id = :id AND lang.code = :languageCode")
    Optional<Label> findByIdWithTranslation(
            @Param("id") Long id,
            @Param("languageCode") String languageCode);

    /**
     * Find labels by topic ID with all relationships eagerly loaded
     * 
     * @param topicId The topic ID
     * @return List of labels with vocabulary loaded
     */
    @Query("SELECT DISTINCT l FROM Label l " +
            "JOIN FETCH l.vocabulary v " +
            "LEFT JOIN FETCH v.translations " +
            "WHERE l.topic.id = :topicId")
    List<Label> findByTopicIdWithVocabulary(@Param("topicId") Long topicId);

    boolean existsByTopicIdAndNumber(Long topicId, Integer number);

    Optional<Label> findByTopicIdAndNumber(Long topicId, Integer number);
}
