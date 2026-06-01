package com.picdict.analyticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryAnalyticsDTO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private Long viewCount;
    private LocalDateTime lastViewedAt;
}
