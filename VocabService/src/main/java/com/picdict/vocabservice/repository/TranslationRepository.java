package com.picdict.vocabservice.repository;

import com.picdict.vocabservice.entity.Translation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TranslationRepository extends JpaRepository<Translation, Long> {
    
    /**
     * Find all translations for a specific vocabulary item
     * @param vocabularyId The vocabulary ID
     * @return List of translations
     */
    List<Translation> findByVocabularyId(Long vocabularyId);
    
    /**
     * Find all translations for a specific language
     * @param languageId The language ID
     * @return List of translations
     */
    List<Translation> findByLanguageId(Long languageId);
    
    /**
     * Find a specific translation for a vocabulary item in a specific language
     * @param vocabularyId The vocabulary ID
     * @param languageId The language ID
     * @return Optional containing the translation if found
     */
    Optional<Translation> findByVocabularyIdAndLanguageId(Long vocabularyId, Long languageId);
    
    /**
     * Find translation by vocabulary ID and language code
     * @param vocabularyId The vocabulary ID
     * @param languageCode The language code (e.g., "ar", "fa")
     * @return Optional containing the translation if found
     */
    @Query("SELECT t FROM Translation t JOIN FETCH t.language l " +
           "WHERE t.vocabulary.id = :vocabularyId AND l.code = :languageCode")
    Optional<Translation> findByVocabularyIdAndLanguageCode(
        @Param("vocabularyId") Long vocabularyId,
        @Param("languageCode") String languageCode
    );
}
