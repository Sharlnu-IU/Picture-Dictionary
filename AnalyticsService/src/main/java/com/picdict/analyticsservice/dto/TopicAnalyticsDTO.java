package com.picdict.analyticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopicAnalyticsDTO {
    private Long id;
    private Long topicId;
    private String topicName;
    private Long categoryId;
    private String categoryName;
    private Long viewCount;
    private LocalDateTime lastViewedAt;
}
