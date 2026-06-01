package com.picdict.vocabservice.service;

import com.picdict.vocabservice.dto.TopicDTO;
import com.picdict.vocabservice.entity.Category;
import com.picdict.vocabservice.entity.Topic;
import com.picdict.vocabservice.repository.CategoryRepository;
import com.picdict.vocabservice.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TopicService {

    private final TopicRepository topicRepository;
    private final CategoryRepository categoryRepository;

    public TopicService(TopicRepository topicRepository, CategoryRepository categoryRepository) {
        this.topicRepository = topicRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Get all topics
     */
    public List<TopicDTO> getAllTopics() {
        return topicRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get topic by ID
     */
    public TopicDTO getTopicById(Long id) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found with id: " + id));
        return convertToDTO(topic);
    }

    /**
     * Get all topics in a category
     */
    public List<TopicDTO> getTopicsByCategory(Long categoryId) {
        return topicRepository.findByCategoryIdWithCategory(categoryId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Create a new topic
     */
    @Transactional
    public TopicDTO createTopic(TopicDTO topicDTO) {
        Category category = categoryRepository.findById(topicDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + topicDTO.getCategoryId()));

        Topic topic = new Topic(topicDTO.getName(), category, topicDTO.getImageId());
        Topic saved = topicRepository.save(topic);
        return convertToDTO(saved);
    }

    /**
     * Update an existing topic
     */
    @Transactional
    public TopicDTO updateTopic(Long id, TopicDTO topicDTO) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found with id: " + id));

        // Update name if provided
        if (topicDTO.getName() != null) {
            topic.setName(topicDTO.getName());
        }

        // Update category if provided
        if (topicDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(topicDTO.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + topicDTO.getCategoryId()));
            topic.setCategory(category);
        }

        // Update image if provided
        if (topicDTO.getImageId() != null) {
            topic.setImageId(topicDTO.getImageId());
        }

        Topic updated = topicRepository.save(topic);
        return convertToDTO(updated);
    }

    /**
     * Delete a topic
     */
    @Transactional
    public void deleteTopic(Long id) {
        if (!topicRepository.existsById(id)) {
            throw new RuntimeException("Topic not found with id: " + id);
        }
        topicRepository.deleteById(id);
    }

    /**
     * Convert Topic entity to DTO
     */
    private TopicDTO convertToDTO(Topic topic) {
        return new TopicDTO(
                topic.getId(),
                topic.getName(),
                topic.getCategory().getId(),
                topic.getCategory().getName(),
                topic.getImageId());
    }
}
