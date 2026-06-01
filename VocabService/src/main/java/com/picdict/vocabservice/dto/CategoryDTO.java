package com.picdict.vocabservice.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for Category with optional topics
 */
public class CategoryDTO {
    private Long id;
    private String name;
    private String logo;
    private List<TopicDTO> topics = new ArrayList<>();

    // Constructors
    public CategoryDTO() {
    }

    public CategoryDTO(Long id, String name, String logo) {
        this.id = id;
        this.name = name;
        this.logo = logo;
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

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public List<TopicDTO> getTopics() {
        return topics;
    }

    public void setTopics(List<TopicDTO> topics) {
        this.topics = topics;
    }
}
