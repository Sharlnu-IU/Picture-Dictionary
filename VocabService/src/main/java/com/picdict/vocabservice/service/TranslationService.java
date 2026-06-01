package com.picdict.vocabservice.service;

import com.picdict.vocabservice.dto.TranslationDTO;
import com.picdict.vocabservice.entity.Language;
import com.picdict.vocabservice.entity.Translation;
import com.picdict.vocabservice.entity.Vocabulary;
import com.picdict.vocabservice.repository.LanguageRepository;
import com.picdict.vocabservice.repository.TranslationRepository;
import com.picdict.vocabservice.repository.VocabularyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TranslationService {

        private final TranslationRepository translationRepository;
        private final VocabularyRepository vocabularyRepository;
        private final LanguageRepository languageRepository;

        public TranslationService(
                        TranslationRepository translationRepository,
                        VocabularyRepository vocabularyRepository,
                        LanguageRepository languageRepository) {
                this.translationRepository = translationRepository;
                this.vocabularyRepository = vocabularyRepository;
                this.languageRepository = languageRepository;
        }

        /**
         * Create a new translation for a vocabulary word (or return existing if
         * duplicate)
         */
        public TranslationDTO createTranslation(TranslationDTO translationDTO) {
                // Find vocabulary
                Vocabulary vocabulary = vocabularyRepository.findById(translationDTO.getVocabularyId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Vocabulary not found with id: " + translationDTO.getVocabularyId()));

                // Find language
                Language language = languageRepository.findByCode(translationDTO.getLanguageCode())
                                .orElseThrow(() -> new RuntimeException(
                                                "Language not found with code: " + translationDTO.getLanguageCode()));

                // Check if translation already exists for this vocabulary + language
                return translationRepository.findByVocabularyIdAndLanguageId(vocabulary.getId(), language.getId())
                                .map(existing -> {
                                        // Update existing translation with new text and audio if provided
                                        existing.setTranslatedText(translationDTO.getTranslatedText());
                                        if (translationDTO.getAudioId() != null) {
                                                existing.setAudioId(translationDTO.getAudioId());
                                        }
                                        Translation saved = translationRepository.save(existing);

                                        TranslationDTO result = new TranslationDTO(
                                                        saved.getId(),
                                                        saved.getTranslatedText(),
                                                        saved.getAudioId(),
                                                        saved.getLanguage().getCode(),
                                                        saved.getLanguage().getName());
                                        result.setVocabularyId(saved.getVocabulary().getId());
                                        return result;
                                })
                                .orElseGet(() -> {
                                        // Create new translation
                                        Translation translation = new Translation(
                                                        vocabulary,
                                                        language,
                                                        translationDTO.getTranslatedText(),
                                                        translationDTO.getAudioId());

                                        Translation saved = translationRepository.save(translation);

                                        TranslationDTO result = new TranslationDTO(
                                                        saved.getId(),
                                                        saved.getTranslatedText(),
                                                        saved.getAudioId(),
                                                        saved.getLanguage().getCode(),
                                                        saved.getLanguage().getName());
                                        result.setVocabularyId(saved.getVocabulary().getId());
                                        return result;
                                });
        }

        /**
         * Update the audioId for an existing translation
         */
        public TranslationDTO updateTranslationAudio(Long translationId, Long audioId) {
                Translation translation = translationRepository.findById(translationId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Translation not found with id: " + translationId));

                translation.setAudioId(audioId);
                Translation saved = translationRepository.save(translation);

                TranslationDTO result = new TranslationDTO(
                                saved.getId(),
                                saved.getTranslatedText(),
                                saved.getAudioId(),
                                saved.getLanguage().getCode(),
                                saved.getLanguage().getName());
                result.setVocabularyId(saved.getVocabulary().getId());
                return result;
        }
}
