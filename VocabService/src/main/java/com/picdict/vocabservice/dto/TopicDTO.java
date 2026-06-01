package com.picdict.vocabservice.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for Topic with optional labels
 */
public class TopicDTO {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private Long imageId;
    private List<LabelDTO> labels = new ArrayList<>();

    // Constructors
    public TopicDTO() {
    }

    public TopicDTO(Long id, String name, Long categoryId, String categoryName, Long imageId) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.imageId = imageId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }

    public List<LabelDTO> getLabels() {
        return labels;
    }

    public void setLabels(List<LabelDTO> labels) {
        this.labels = labels;
    }
}
