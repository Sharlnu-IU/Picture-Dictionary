package com.picdict.vocabservice.repository;

import com.picdict.vocabservice.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {
    
    /**
     * Find a language by its code (e.g., "ar", "fa", "es")
     * @param code The language code
     * @return Optional containing the language if found
     */
    Optional<Language> findByCode(String code);
    
    /**
     * Check if a language exists by code
     * @param code The language code
     * @return true if language exists
     */
    boolean existsByCode(String code);
}
