package com.picdict.vocabservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for Label with coordinates and vocabulary/translation info
 * This is the main response object for displaying labels on images
 */
public class LabelDTO {
    private Long id;
    private Integer number;

    // Support multiple JSON field shapes (camelCase and snake_case)
    @JsonProperty("xCoordinate")
    @com.fasterxml.jackson.annotation.JsonAlias({ "xCoordinate", "x_coordinate", "x" })
    private Integer xCoordinate;

    @JsonProperty("yCoordinate")
    @com.fasterxml.jackson.annotation.JsonAlias({ "yCoordinate", "y_coordinate", "y" })
    private Integer yCoordinate;
    private String englishText;
    private String translatedText;
    private Long audioId;
    private Long vocabularyId;
    private Long topicId;
    private Long categoryId;

    // Constructors
    public LabelDTO() {
    }

    public LabelDTO(Long id, Integer number, Integer xCoordinate, Integer yCoordinate,
            String englishText, String translatedText, Long audioId,
            Long vocabularyId, Long topicId, Long categoryId) {
        this.id = id;
        this.number = number;
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
        this.englishText = englishText;
        this.translatedText = translatedText;
        this.audioId = audioId;
        this.vocabularyId = vocabularyId;
        this.topicId = topicId;
        this.categoryId = categoryId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public Integer getXCoordinate() {
        return xCoordinate;
    }

    public void setXCoordinate(Integer xCoordinate) {
        this.xCoordinate = xCoordinate;
    }

    public Integer getYCoordinate() {
        return yCoordinate;
    }

    public void setYCoordinate(Integer yCoordinate) {
        this.yCoordinate = yCoordinate;
    }

    public String getEnglishText() {
        return englishText;
    }

    public void setEnglishText(String englishText) {
        this.englishText = englishText;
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

    public Long getVocabularyId() {
        return vocabularyId;
    }

    public void setVocabularyId(Long vocabularyId) {
        this.vocabularyId = vocabularyId;
    }

    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
