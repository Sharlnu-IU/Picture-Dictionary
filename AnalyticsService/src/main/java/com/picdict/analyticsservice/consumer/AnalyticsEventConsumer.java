package com.picdict.analyticsservice.consumer;

import com.picdict.analyticsservice.config.RabbitMQConfig;
import com.picdict.analyticsservice.dto.CategoryViewEvent;
import com.picdict.analyticsservice.dto.TopicViewEvent;
import com.picdict.analyticsservice.entity.CategoryAnalytics;
import com.picdict.analyticsservice.entity.TopicAnalytics;
import com.picdict.analyticsservice.repository.CategoryAnalyticsRepository;
import com.picdict.analyticsservice.repository.TopicAnalyticsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class AnalyticsEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsEventConsumer.class);

    private final CategoryAnalyticsRepository categoryAnalyticsRepository;
    private final TopicAnalyticsRepository topicAnalyticsRepository;

    public AnalyticsEventConsumer(CategoryAnalyticsRepository categoryAnalyticsRepository,
            TopicAnalyticsRepository topicAnalyticsRepository) {
        this.categoryAnalyticsRepository = categoryAnalyticsRepository;
        this.topicAnalyticsRepository = topicAnalyticsRepository;
    }

    /**
     * Consume category view events from RabbitMQ
     */
    @RabbitListener(queues = RabbitMQConfig.CATEGORY_VIEW_QUEUE)
    @Transactional
    public void handleCategoryViewEvent(CategoryViewEvent event) {
        logger.info("Received category view event: categoryId={}, categoryName={}",
                event.getCategoryId(), event.getCategoryName());

        try {
            Optional<CategoryAnalytics> existing = categoryAnalyticsRepository
                    .findByCategoryId(event.getCategoryId());

            if (existing.isPresent()) {
                // Update existing record
                CategoryAnalytics analytics = existing.get();
                analytics.incrementViewCount();
                analytics.setCategoryName(event.getCategoryName()); // Update name if changed
                categoryAnalyticsRepository.save(analytics);
                logger.info("Updated category analytics: categoryId={}, viewCount={}",
                        event.getCategoryId(), analytics.getViewCount());
            } else {
                // Create new record
                CategoryAnalytics analytics = new CategoryAnalytics();
                analytics.setCategoryId(event.getCategoryId());
                analytics.setCategoryName(event.getCategoryName());
                analytics.setViewCount(1L);
                analytics.setLastViewedAt(event.getTimestamp());
                categoryAnalyticsRepository.save(analytics);
                logger.info("Created new category analytics: categoryId={}", event.getCategoryId());
            }
        } catch (Exception e) {
            logger.error("Error processing category view event: categoryId={}",
                    event.getCategoryId(), e);
            throw e; // Re-throw to trigger retry mechanism
        }
    }

    /**
     * Consume topic view events from RabbitMQ
     */
    @RabbitListener(queues = RabbitMQConfig.TOPIC_VIEW_QUEUE)
    @Transactional
    public void handleTopicViewEvent(TopicViewEvent event) {
        logger.info("Received topic view event: topicId={}, topicName={}, categoryId={}",
                event.getTopicId(), event.getTopicName(), event.getCategoryId());

        try {
            Optional<TopicAnalytics> existing = topicAnalyticsRepository
                    .findByTopicId(event.getTopicId());

            if (existing.isPresent()) {
                // Update existing record
                TopicAnalytics analytics = existing.get();
                analytics.incrementViewCount();
                analytics.setTopicName(event.getTopicName()); // Update name if changed
                analytics.setCategoryName(event.getCategoryName());
                topicAnalyticsRepository.save(analytics);
                logger.info("Updated topic analytics: topicId={}, viewCount={}",
                        event.getTopicId(), analytics.getViewCount());
            } else {
                // Create new record
                TopicAnalytics analytics = new TopicAnalytics();
                analytics.setTopicId(event.getTopicId());
                analytics.setTopicName(event.getTopicName());
                analytics.setCategoryId(event.getCategoryId());
                analytics.setCategoryName(event.getCategoryName());
                analytics.setViewCount(1L);
                analytics.setLastViewedAt(event.getTimestamp());
                topicAnalyticsRepository.save(analytics);
                logger.info("Created new topic analytics: topicId={}", event.getTopicId());
            }
        } catch (Exception e) {
            logger.error("Error processing topic view event: topicId={}",
                    event.getTopicId(), e);
            throw e; // Re-throw to trigger retry mechanism
        }
    }
}
