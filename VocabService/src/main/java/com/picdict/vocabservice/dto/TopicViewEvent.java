package com.picdict.vocabservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopicViewEvent {
    private Long topicId;
    private String topicName;
    private Long categoryId;
    private String categoryName;
    private LocalDateTime timestamp;
    private String eventType = "TOPIC_VIEW";

    public TopicViewEvent(Long topicId, String topicName, Long categoryId, String categoryName) {
        this.topicId = topicId;
        this.topicName = topicName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.timestamp = LocalDateTime.now();
        this.eventType = "TOPIC_VIEW";
    }
}
