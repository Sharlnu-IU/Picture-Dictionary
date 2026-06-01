package com.picdict.mediaservice.model;

import jakarta.persistence.*;

@Entity
@Table(name = "audios")
public class Audio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filepath;

    @Column(name = "translation_id")
    private Integer translationId;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFilepath() { return filepath; }
    public void setFilepath(String filepath) { this.filepath = filepath; }

    public Integer getTranslationId() { return translationId; }
    public void setTranslationId(Integer translationId) { this.translationId = translationId; }
}
