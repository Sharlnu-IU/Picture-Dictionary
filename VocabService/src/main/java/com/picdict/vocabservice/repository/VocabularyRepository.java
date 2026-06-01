package com.picdict.vocabservice.repository;

import com.picdict.vocabservice.entity.Vocabulary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocabularyRepository extends JpaRepository<Vocabulary, Long> {
    
    /**
     * Find vocabulary by English text
     * @param englishText The English text
     * @return Optional containing the vocabulary if found
     */
    Optional<Vocabulary> findByEnglishText(String englishText);
    
    /**
     * Find vocabulary with all its translations eagerly loaded
     * @param id The vocabulary ID
     * @return Optional containing vocabulary with translations
     */
    @Query("SELECT v FROM Vocabulary v LEFT JOIN FETCH v.translations WHERE v.id = :id")
    Optional<Vocabulary> findByIdWithTranslations(@Param("id") Long id);
    
    /**
     * Find vocabulary with translations for a specific language
     * @param id The vocabulary ID
     * @param languageCode The language code (e.g., "ar", "fa")
     * @return Optional containing vocabulary with filtered translations
     */
    @Query("SELECT v FROM Vocabulary v LEFT JOIN FETCH v.translations t " +
           "LEFT JOIN FETCH t.language l WHERE v.id = :id AND l.code = :languageCode")
    Optional<Vocabulary> findByIdWithTranslationForLanguage(
        @Param("id") Long id, 
        @Param("languageCode") String languageCode
    );
    
    /**
     * Find all vocabulary items with their translations
     * @return List of all vocabulary with translations loaded
     */
    @Query("SELECT DISTINCT v FROM Vocabulary v LEFT JOIN FETCH v.translations")
    List<Vocabulary> findAllWithTranslations();
}
