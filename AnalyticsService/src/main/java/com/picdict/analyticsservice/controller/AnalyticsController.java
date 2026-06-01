package com.picdict.analyticsservice.controller;

import com.picdict.analyticsservice.dto.AnalyticsSummaryDTO;
import com.picdict.analyticsservice.dto.CategoryAnalyticsDTO;
import com.picdict.analyticsservice.dto.TopicAnalyticsDTO;
import com.picdict.analyticsservice.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /**
     * GET /api/analytics/categories/top?limit=10
     * Get top N most viewed categories (default 10)
     */
    @GetMapping("/categories/top")
    public ResponseEntity<List<CategoryAnalyticsDTO>> getTopCategories(
            @RequestParam(defaultValue = "10") int limit) {
        List<CategoryAnalyticsDTO> categories = analyticsService.getTopCategories(limit);
        return ResponseEntity.ok(categories);
    }

    /**
     * GET /api/analytics/topics/top?limit=10
     * Get top N most viewed topics (default 10)
     */
    @GetMapping("/topics/top")
    public ResponseEntity<List<TopicAnalyticsDTO>> getTopTopics(
            @RequestParam(defaultValue = "10") int limit) {
        List<TopicAnalyticsDTO> topics = analyticsService.getTopTopics(limit);
        return ResponseEntity.ok(topics);
    }

    /**
     * GET /api/analytics/categories/{categoryId}
     * Get analytics for a specific category
     */
    @GetMapping("/categories/{categoryId}")
    public ResponseEntity<CategoryAnalyticsDTO> getCategoryAnalytics(
            @PathVariable Long categoryId) {
        CategoryAnalyticsDTO analytics = analyticsService.getCategoryAnalytics(categoryId);
        return ResponseEntity.ok(analytics);
    }

    /**
     * GET /api/analytics/topics/{topicId}
     * Get analytics for a specific topic
     */
    @GetMapping("/topics/{topicId}")
    public ResponseEntity<TopicAnalyticsDTO> getTopicAnalytics(
            @PathVariable Long topicId) {
        TopicAnalyticsDTO analytics = analyticsService.getTopicAnalytics(topicId);
        return ResponseEntity.ok(analytics);
    }

    /**
     * GET /api/analytics/summary
     * Get overall analytics summary
     */
    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummaryDTO> getAnalyticsSummary() {
        AnalyticsSummaryDTO summary = analyticsService.getAnalyticsSummary();
        return ResponseEntity.ok(summary);
    }

    /**
     * GET /api/analytics/categories/{categoryId}/topics
     * Get topics in a category ordered by view count
     */
    @GetMapping("/categories/{categoryId}/topics")
    public ResponseEntity<List<TopicAnalyticsDTO>> getTopicsByCategory(
            @PathVariable Long categoryId) {
        List<TopicAnalyticsDTO> topics = analyticsService.getTopicsByCategory(categoryId);
        return ResponseEntity.ok(topics);
    }
}
