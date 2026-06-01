package com.picdict.vocabservice.service;

import com.picdict.vocabservice.dto.TranslationDTO;
import com.picdict.vocabservice.dto.VocabularyDTO;
import com.picdict.vocabservice.entity.Translation;
import com.picdict.vocabservice.entity.Vocabulary;
import com.picdict.vocabservice.repository.VocabularyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class VocabularyService {

    private final VocabularyRepository vocabularyRepository;

    public VocabularyService(VocabularyRepository vocabularyRepository) {
        this.vocabularyRepository = vocabularyRepository;
    }

    /**
     * Get all vocabulary items with all translations
     */
    public List<VocabularyDTO> getAllVocabulary() {
        return vocabularyRepository.findAllWithTranslations().stream()
                .map(this::convertToDTOWithAllTranslations)
                .collect(Collectors.toList());
    }

    /**
     * Get vocabulary by ID with all translations
     */
    public VocabularyDTO getVocabularyById(Long id) {
        Vocabulary vocabulary = vocabularyRepository.findByIdWithTranslations(id)
                .orElseThrow(() -> new RuntimeException("Vocabulary not found with id: " + id));
        return convertToDTOWithAllTranslations(vocabulary);
    }

    /**
     * Get vocabulary by ID with translation for specific language
     */
    public VocabularyDTO getVocabularyByIdForLanguage(Long id, String languageCode) {
        Vocabulary vocabulary = vocabularyRepository.findByIdWithTranslationForLanguage(id, languageCode)
                .orElseThrow(() -> new RuntimeException(
                        "Vocabulary not found with id: " + id + " for language: " + languageCode));
        return convertToDTOWithAllTranslations(vocabulary);
    }

    /**
     * Create a new vocabulary entry (or return existing if duplicate English text)
     */
    @Transactional
    public VocabularyDTO createVocabulary(VocabularyDTO vocabularyDTO) {
        // Check if vocabulary with this English text already exists
        return vocabularyRepository.findByEnglishText(vocabularyDTO.getEnglishText())
                .map(this::convertToDTOWithAllTranslations)
                .orElseGet(() -> {
                    Vocabulary vocabulary = new Vocabulary(vocabularyDTO.getEnglishText());
                    Vocabulary saved = vocabularyRepository.save(vocabulary);
                    return convertToDTOWithAllTranslations(saved);
                });
    }

    /**
     * Convert Vocabulary entity to DTO with all translations
     */
    private VocabularyDTO convertToDTOWithAllTranslations(Vocabulary vocabulary) {
        VocabularyDTO dto = new VocabularyDTO(
                vocabulary.getId(),
                vocabulary.getEnglishText());

        List<TranslationDTO> translationDTOs = vocabulary.getTranslations().stream()
                .map(this::convertTranslationToDTO)
                .collect(Collectors.toList());

        dto.setTranslations(translationDTOs);
        return dto;
    }

    /**
     * Convert Translation entity to DTO
     */
    private TranslationDTO convertTranslationToDTO(Translation translation) {
        return new TranslationDTO(
                translation.getId(),
                translation.getTranslatedText(),
                translation.getAudioId(),
                translation.getLanguage().getCode(),
                translation.getLanguage().getName());
    }
}
