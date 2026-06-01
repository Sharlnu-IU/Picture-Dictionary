package com.picdict.vocabservice.controller;

import com.picdict.vocabservice.dto.TopicDTO;
import com.picdict.vocabservice.publisher.AnalyticsPublisher;
import com.picdict.vocabservice.service.TopicService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    private final TopicService topicService;
    private final AnalyticsPublisher analyticsPublisher;

    public TopicController(TopicService topicService, AnalyticsPublisher analyticsPublisher) {
        this.topicService = topicService;
        this.analyticsPublisher = analyticsPublisher;
    }

    /**
     * GET /api/topics
     * Get all topics
     */
    @GetMapping
    public ResponseEntity<List<TopicDTO>> getAllTopics() {
        List<TopicDTO> topics = topicService.getAllTopics();
        return ResponseEntity.ok(topics);
    }

    /**
     * GET /api/topics/{id}
     * Get topic by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<TopicDTO> getTopicById(@PathVariable Long id) {
        TopicDTO topic = topicService.getTopicById(id);
        // Publish topic view event asynchronously
        analyticsPublisher.publishTopicView(topic.getId(), topic.getName(),
                topic.getCategoryId(), topic.getCategoryName());
        return ResponseEntity.ok(topic);
    }

    /**
     * GET /api/topics/category/{categoryId}
     * Get all topics in a specific category
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<TopicDTO>> getTopicsByCategory(@PathVariable Long categoryId) {
        List<TopicDTO> topics = topicService.getTopicsByCategory(categoryId);
        // Publish category view event when accessing topics by category
        if (!topics.isEmpty()) {
            analyticsPublisher.publishCategoryView(categoryId, topics.get(0).getCategoryName());
        }
        return ResponseEntity.ok(topics);
    }

    /**
     * POST /api/topics
     * Create a new topic
     */
    @PostMapping
    public ResponseEntity<TopicDTO> createTopic(@RequestBody TopicDTO topicDTO) {
        TopicDTO created = topicService.createTopic(topicDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/topics/{id}
     * Update an existing topic
     */
    @PutMapping("/{id}")
    public ResponseEntity<TopicDTO> updateTopic(@PathVariable Long id, @RequestBody TopicDTO topicDTO) {
        TopicDTO updated = topicService.updateTopic(id, topicDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/topics/{id}
     * Delete a topic
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTopic(@PathVariable Long id) {
        topicService.deleteTopic(id);
        return ResponseEntity.noContent().build();
    }
}
