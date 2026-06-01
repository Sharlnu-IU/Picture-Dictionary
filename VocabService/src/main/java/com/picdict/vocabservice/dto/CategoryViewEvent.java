package com.picdict.vocabservice.dto;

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

    public CategoryViewEvent(Long categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.timestamp = LocalDateTime.now();
        this.eventType = "CATEGORY_VIEW";
    }
}
