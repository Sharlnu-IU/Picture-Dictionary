package com.picdict.analyticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsSummaryDTO {
    private Long totalCategoryViews;
    private Long totalTopicViews;
    private Long uniqueCategoriesViewed;
    private Long uniqueTopicsViewed;
    private CategoryAnalyticsDTO mostViewedCategory;
    private TopicAnalyticsDTO mostViewedTopic;
}
