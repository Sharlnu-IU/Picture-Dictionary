package com.picdict.analyticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryViewEvent {
    private Long categoryId;
    private String categoryName;
    private LocalDateTime timestamp;
    private String eventType = "CATEGORY_VIEW";
}
