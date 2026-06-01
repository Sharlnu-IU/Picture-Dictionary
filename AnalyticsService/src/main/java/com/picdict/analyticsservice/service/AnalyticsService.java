package com.picdict.analyticsservice.service;

import com.picdict.analyticsservice.dto.AnalyticsSummaryDTO;
import com.picdict.analyticsservice.dto.CategoryAnalyticsDTO;
import com.picdict.analyticsservice.dto.TopicAnalyticsDTO;
import com.picdict.analyticsservice.entity.CategoryAnalytics;
import com.picdict.analyticsservice.entity.TopicAnalytics;
import com.picdict.analyticsservice.repository.CategoryAnalyticsRepository;
import com.picdict.analyticsservice.repository.TopicAnalyticsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private final CategoryAnalyticsRepository categoryAnalyticsRepository;
    private final TopicAnalyticsRepository topicAnalyticsRepository;

    public AnalyticsService(CategoryAnalyticsRepository categoryAnalyticsRepository,
            TopicAnalyticsRepository topicAnalyticsRepository) {
        this.categoryAnalyticsRepository = categoryAnalyticsRepository;
        this.topicAnalyticsRepository = topicAnalyticsRepository;
    }

    /**
     * Get top N most viewed categories
     */
    public List<CategoryAnalyticsDTO> getTopCategories(int limit) {
        List<CategoryAnalytics> categories = limit > 0
                ? categoryAnalyticsRepository.findTop10ByOrderByViewCountDesc()
                : categoryAnalyticsRepository.findAllByOrderByViewCountDesc();

        return categories.stream()
                .limit(limit > 0 ? limit : Long.MAX_VALUE)
                .map(this::convertToCategoryDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get top N most viewed topics
     */
    public List<TopicAnalyticsDTO> getTopTopics(int limit) {
        List<TopicAnalytics> topics = limit > 0
                ? topicAnalyticsRepository.findTop10ByOrderByViewCountDesc()
                : topicAnalyticsRepository.findAllByOrderByViewCountDesc();

        return topics.stream()
                .limit(limit > 0 ? limit : Long.MAX_VALUE)
                .map(this::convertToTopicDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get analytics for a specific category
     */
    public CategoryAnalyticsDTO getCategoryAnalytics(Long categoryId) {
        CategoryAnalytics analytics = categoryAnalyticsRepository.findByCategoryId(categoryId)
                .orElseThrow(() -> new RuntimeException("No analytics found for category: " + categoryId));
        return convertToCategoryDTO(analytics);
    }

    /**
     * Get analytics for a specific topic
     */
    public TopicAnalyticsDTO getTopicAnalytics(Long topicId) {
        TopicAnalytics analytics = topicAnalyticsRepository.findByTopicId(topicId)
                .orElseThrow(() -> new RuntimeException("No analytics found for topic: " + topicId));
        return convertToTopicDTO(analytics);
    }

    /**
     * Get overall analytics summary
     */
    public AnalyticsSummaryDTO getAnalyticsSummary() {
        List<CategoryAnalytics> allCategories = categoryAnalyticsRepository.findAll();
        List<TopicAnalytics> allTopics = topicAnalyticsRepository.findAll();

        long totalCategoryViews = allCategories.stream()
                .mapToLong(CategoryAnalytics::getViewCount)
                .sum();

        long totalTopicViews = allTopics.stream()
                .mapToLong(TopicAnalytics::getViewCount)
                .sum();

        CategoryAnalyticsDTO mostViewedCategory = allCategories.stream()
                .max((a, b) -> Long.compare(a.getViewCount(), b.getViewCount()))
                .map(this::convertToCategoryDTO)
                .orElse(null);

        TopicAnalyticsDTO mostViewedTopic = allTopics.stream()
                .max((a, b) -> Long.compare(a.getViewCount(), b.getViewCount()))
                .map(this::convertToTopicDTO)
                .orElse(null);

        return new AnalyticsSummaryDTO(
                totalCategoryViews,
                totalTopicViews,
                (long) allCategories.size(),
                (long) allTopics.size(),
                mostViewedCategory,
                mostViewedTopic);
    }

    /**
     * Get topics by category ordered by view count
     */
    public List<TopicAnalyticsDTO> getTopicsByCategory(Long categoryId) {
        List<TopicAnalytics> topics = topicAnalyticsRepository
                .findByCategoryIdOrderByViewCountDesc(categoryId);

        return topics.stream()
                .map(this::convertToTopicDTO)
                .collect(Collectors.toList());
    }

    // Helper methods to convert entities to DTOs
    private CategoryAnalyticsDTO convertToCategoryDTO(CategoryAnalytics entity) {
        return new CategoryAnalyticsDTO(
                entity.getId(),
                entity.getCategoryId(),
                entity.getCategoryName(),
                entity.getViewCount(),
                entity.getLastViewedAt());
    }

    private TopicAnalyticsDTO convertToTopicDTO(TopicAnalytics entity) {
        return new TopicAnalyticsDTO(
                entity.getId(),
                entity.getTopicId(),
                entity.getTopicName(),
                entity.getCategoryId(),
                entity.getCategoryName(),
                entity.getViewCount(),
                entity.getLastViewedAt());
    }
}
