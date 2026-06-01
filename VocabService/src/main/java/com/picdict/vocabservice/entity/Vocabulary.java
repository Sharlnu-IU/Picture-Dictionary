package com.picdict.vocabservice.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vocabulary")
public class Vocabulary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "english_text", columnDefinition = "TEXT")
    private String englishText;

    @OneToMany(mappedBy = "vocabulary", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Translation> translations = new ArrayList<>();

    @OneToMany(mappedBy = "vocabulary", cascade = CascadeType.ALL)
    private List<Label> labels = new ArrayList<>();

    // Constructors
    public Vocabulary() {
    }

    public Vocabulary(String englishText) {
        this.englishText = englishText;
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

    public List<Translation> getTranslations() {
        return translations;
    }

    public void setTranslations(List<Translation> translations) {
        this.translations = translations;
    }

    public List<Label> getLabels() {
        return labels;
    }

    public void setLabels(List<Label> labels) {
        this.labels = labels;
    }

    // Helper method to add translation
    public void addTranslation(Translation translation) {
        translations.add(translation);
        translation.setVocabulary(this);
    }

    @Override
    public String toString() {
        return "Vocabulary{" +
                "id=" + id +
                ", englishText='" + englishText + '\'' +
                '}';
    }
}
