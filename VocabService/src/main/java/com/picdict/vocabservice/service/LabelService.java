package com.picdict.vocabservice.service;

import com.picdict.vocabservice.dto.LabelDTO;
import com.picdict.vocabservice.entity.Category;
import com.picdict.vocabservice.entity.Label;
import com.picdict.vocabservice.entity.Topic;
import com.picdict.vocabservice.entity.Translation;
import com.picdict.vocabservice.entity.Vocabulary;
import com.picdict.vocabservice.repository.CategoryRepository;
import com.picdict.vocabservice.repository.LabelRepository;
import com.picdict.vocabservice.repository.LanguageRepository;
import com.picdict.vocabservice.repository.TopicRepository;
import com.picdict.vocabservice.repository.VocabularyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class LabelService {

        private static final Logger log = LoggerFactory.getLogger(LabelService.class);

        private final LabelRepository labelRepository;
        private final LanguageRepository languageRepository;
        private final CategoryRepository categoryRepository;
        private final TopicRepository topicRepository;
        private final VocabularyRepository vocabularyRepository;

        public LabelService(
                        LabelRepository labelRepository,
                        LanguageRepository languageRepository,
                        CategoryRepository categoryRepository,
                        TopicRepository topicRepository,
                        VocabularyRepository vocabularyRepository) {
                this.labelRepository = labelRepository;
                this.languageRepository = languageRepository;
                this.categoryRepository = categoryRepository;
                this.topicRepository = topicRepository;
                this.vocabularyRepository = vocabularyRepository;
        }

        /**
         * Get all labels for a topic with translations in a specific language
         * This is the MAIN method the UI will use!
         */
        public List<LabelDTO> getLabelsByTopicAndLanguage(Long topicId, String languageCode) {
                // Validate language exists
                if (!languageRepository.existsByCode(languageCode)) {
                        throw new RuntimeException("Invalid language code: " + languageCode);
                }

                // Fetch labels with translations for the specific language
                List<Label> labels = labelRepository.findByTopicIdWithTranslations(topicId, languageCode);

                return labels.stream()
                                .map(label -> convertToDTO(label, languageCode))
                                .collect(Collectors.toList());
        }

        /**
         * Get a single label by ID with translation in a specific language
         */
        public LabelDTO getLabelByIdAndLanguage(Long labelId, String languageCode) {
                // Validate language exists
                if (!languageRepository.existsByCode(languageCode)) {
                        throw new RuntimeException("Invalid language code: " + languageCode);
                }

                Label label = labelRepository.findByIdWithTranslation(labelId, languageCode)
                                .orElseThrow(() -> new RuntimeException("Label not found with id: " + labelId));

                return convertToDTO(label, languageCode);
        }

        /**
         * Get all labels for a topic (with all translations)
         */
        public List<LabelDTO> getLabelsByTopic(Long topicId) {
                List<Label> labels = labelRepository.findByTopicIdWithVocabulary(topicId);

                // Default to English if no language specified
                return labels.stream()
                                .map(label -> convertToDTO(label, "en"))
                                .collect(Collectors.toList());
        }

        /**
         * Create a new label
         */
        @Transactional
        public LabelDTO createLabel(LabelDTO labelDTO) {
                log.info("Received label creation request: id={}, number={}, x={}, y={}, vocabId={}, topicId={}, categoryId={}",
                                labelDTO.getId(), labelDTO.getNumber(), labelDTO.getXCoordinate(),
                                labelDTO.getYCoordinate(),
                                labelDTO.getVocabularyId(), labelDTO.getTopicId(), labelDTO.getCategoryId());

                if (labelDTO.getXCoordinate() == null || labelDTO.getYCoordinate() == null) {
                        log.error("Label coordinates are null: x={}, y={}", labelDTO.getXCoordinate(),
                                        labelDTO.getYCoordinate());
                        throw new RuntimeException("Label coordinates are required");
                }
                // If a label with the same topic/number already exists, treat this as an upsert
                if (labelDTO.getTopicId() != null && labelDTO.getNumber() != null) {
                        Optional<Label> existing = labelRepository.findByTopicIdAndNumber(
                                        labelDTO.getTopicId(), labelDTO.getNumber());
                        if (existing.isPresent()) {
                                log.info("Label already exists for topic/number, applying update instead of create");
                                return updateLabel(existing.get().getId(), labelDTO);
                        }
                }

                log.info("Creating label: topicId={}, categoryId={}, vocabId={}, number={}, x={}, y={}",
                                labelDTO.getTopicId(), labelDTO.getCategoryId(), labelDTO.getVocabularyId(),
                                labelDTO.getNumber(), labelDTO.getXCoordinate(), labelDTO.getYCoordinate());

                // Find category
                Category category = categoryRepository.findById(labelDTO.getCategoryId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Category not found with id: " + labelDTO.getCategoryId()));

                // Find topic
                Topic topic = topicRepository.findById(labelDTO.getTopicId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Topic not found with id: " + labelDTO.getTopicId()));

                // Find vocabulary
                Vocabulary vocabulary = vocabularyRepository.findById(labelDTO.getVocabularyId())
                                .orElseThrow(() -> new RuntimeException(
                                                "Vocabulary not found with id: " + labelDTO.getVocabularyId()));

                // Create label
                Label label = new Label(
                                category,
                                topic,
                                vocabulary,
                                labelDTO.getNumber(),
                                labelDTO.getXCoordinate(),
                                labelDTO.getYCoordinate());

                Label saved = labelRepository.save(label);

                // Return DTO (default to English for the translation)
                return convertToDTO(saved, "en");
        }

        /**
         * Update an existing label (coordinates/number/vocabulary link)
         */
        @Transactional
        public LabelDTO updateLabel(Long id, LabelDTO labelDTO) {
                Label label = labelRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Label not found with id: " + id));

                if (labelDTO.getNumber() != null) {
                        label.setNumber(labelDTO.getNumber());
                }
                if (labelDTO.getXCoordinate() != null) {
                        label.setXCoordinate(labelDTO.getXCoordinate());
                }
                if (labelDTO.getYCoordinate() != null) {
                        label.setYCoordinate(labelDTO.getYCoordinate());
                }
                if (labelDTO.getVocabularyId() != null) {
                        Vocabulary vocabulary = vocabularyRepository.findById(labelDTO.getVocabularyId())
                                        .orElseThrow(() -> new RuntimeException(
                                                        "Vocabulary not found with id: " + labelDTO.getVocabularyId()));
                        label.setVocabulary(vocabulary);
                }
                if (labelDTO.getTopicId() != null) {
                        Topic topic = topicRepository.findById(labelDTO.getTopicId())
                                        .orElseThrow(() -> new RuntimeException(
                                                        "Topic not found with id: " + labelDTO.getTopicId()));
                        label.setTopic(topic);
                }
                if (labelDTO.getCategoryId() != null) {
                        Category category = categoryRepository.findById(labelDTO.getCategoryId())
                                        .orElseThrow(() -> new RuntimeException(
                                                        "Category not found with id: " + labelDTO.getCategoryId()));
                        label.setCategory(category);
                }

                Label saved = labelRepository.save(label);
                return convertToDTO(saved, "en");
        }

        /**
         * Delete a label
         */
        @Transactional
        public void deleteLabel(Long id) {
                if (!labelRepository.existsById(id)) {
                        throw new RuntimeException("Label not found with id: " + id);
                }
                labelRepository.deleteById(id);
        }

        /**
         * Convert Label entity to DTO with translation for specific language
         */
        private LabelDTO convertToDTO(Label label, String languageCode) {
                // Allow English fallback without requiring a stored translation entry
                Translation translation = label.getVocabulary().getTranslations().stream()
                                .filter(t -> t.getLanguage().getCode().equals(languageCode))
                                .findFirst()
                                .orElse(null);

                // If the requested language is English and no translation exists, use the base
                // vocabulary text
                if (translation == null && "en".equalsIgnoreCase(languageCode)) {
                        return new LabelDTO(
                                        label.getId(),
                                        label.getNumber(),
                                        label.getXCoordinate(),
                                        label.getYCoordinate(),
                                        label.getVocabulary().getEnglishText(),
                                        label.getVocabulary().getEnglishText(),
                                        null,
                                        label.getVocabulary().getId(),
                                        label.getTopic().getId(),
                                        label.getCategory().getId());
                }

                if (translation == null) {
                        throw new RuntimeException(
                                        "Translation not found for vocabulary: "
                                                        + label.getVocabulary().getEnglishText() +
                                                        " in language: " + languageCode);
                }

                return new LabelDTO(
                                label.getId(),
                                label.getNumber(),
                                label.getXCoordinate(),
                                label.getYCoordinate(),
                                label.getVocabulary().getEnglishText(),
                                translation.getTranslatedText(),
                                translation.getAudioId(),
                                label.getVocabulary().getId(),
                                label.getTopic().getId(),
                                label.getCategory().getId());
        }
}
