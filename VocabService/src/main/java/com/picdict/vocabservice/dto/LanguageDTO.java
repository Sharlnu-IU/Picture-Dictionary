package com.picdict.vocabservice.dto;

/**
 * DTO for Language information
 */
public class LanguageDTO {
    private Long id;
    private String name;
    private String code;

    // Constructors
    public LanguageDTO() {
    }

    public LanguageDTO(Long id, String name, String code) {
        this.id = id;
        this.name = name;
        this.code = code;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
