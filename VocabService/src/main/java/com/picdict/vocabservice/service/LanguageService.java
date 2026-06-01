package com.picdict.vocabservice.service;

import com.picdict.vocabservice.dto.LanguageDTO;
import com.picdict.vocabservice.entity.Language;
import com.picdict.vocabservice.repository.LanguageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class LanguageService {

    private final LanguageRepository languageRepository;

    public LanguageService(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    /**
     * Get all available languages
     */
    public List<LanguageDTO> getAllLanguages() {
        return languageRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get language by ID
     */
    public LanguageDTO getLanguageById(Long id) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Language not found with id: " + id));
        return convertToDTO(language);
    }

    /**
     * Get language by code (e.g., "ar", "fa")
     */
    public LanguageDTO getLanguageByCode(String code) {
        Language language = languageRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Language not found with code: " + code));
        return convertToDTO(language);
    }

    /**
     * Check if language exists by code
     */
    public boolean languageExists(String code) {
        return languageRepository.existsByCode(code);
    }

    /**
     * Convert Language entity to DTO
     */
    private LanguageDTO convertToDTO(Language language) {
        return new LanguageDTO(
                language.getId(),
                language.getName(),
                language.getCode()
        );
    }
}
