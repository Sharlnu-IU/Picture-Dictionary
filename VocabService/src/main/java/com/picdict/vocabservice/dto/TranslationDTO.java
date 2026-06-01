package com.picdict.vocabservice.dto;

/**
 * DTO for Translation with audio reference
 * This is what gets sent to the client for a specific language
 */
public class TranslationDTO {
    private Long id;
    private Long vocabularyId; // For creating translations
    private String translatedText;
    private Long audioId; // Reference to MediaService
    private String languageCode; // e.g., "ar", "fa"
    private String languageName; // e.g., "Arabic", "Persian"

    // Constructors
    public TranslationDTO() {
    }

    public TranslationDTO(Long id, String translatedText, Long audioId, String languageCode, String languageName) {
        this.id = id;
        this.translatedText = translatedText;
        this.audioId = audioId;
        this.languageCode = languageCode;
        this.languageName = languageName;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVocabularyId() {
        return vocabularyId;
    }

    public void setVocabularyId(Long vocabularyId) {
        this.vocabularyId = vocabularyId;
    }

    public String getTranslatedText() {
        return translatedText;
    }

    public void setTranslatedText(String translatedText) {
        this.translatedText = translatedText;
    }

    public Long getAudioId() {
        return audioId;
    }

    public void setAudioId(Long audioId) {
        this.audioId = audioId;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    public String getLanguageName() {
        return languageName;
    }

    public void setLanguageName(String languageName) {
        this.languageName = languageName;
    }
}
