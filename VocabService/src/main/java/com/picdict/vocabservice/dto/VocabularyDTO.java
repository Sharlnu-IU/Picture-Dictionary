package com.picdict.vocabservice.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for Vocabulary with translations
 */
public class VocabularyDTO {
    private Long id;
    private String englishText;
    private List<TranslationDTO> translations = new ArrayList<>();

    // Constructors
    public VocabularyDTO() {
    }

    public VocabularyDTO(Long id, String englishText) {
        this.id = id;
        this.englishText = englishText;
    }

    public VocabularyDTO(Long id, String englishText, List<TranslationDTO> translations) {
        this.id = id;
        this.englishText = englishText;
        this.translations = translations;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEnglishText() {
        return englishText;
    }

    public void setEnglishText(String englishText) {
        this.englishText = englishText;
    }

    public List<TranslationDTO> getTranslations() {
        return translations;
    }

    public void setTranslations(List<TranslationDTO> translations) {
        this.translations = translations;
    }
}
