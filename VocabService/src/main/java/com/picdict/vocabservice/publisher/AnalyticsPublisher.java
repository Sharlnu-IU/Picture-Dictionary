package com.picdict.vocabservice.publisher;

import com.picdict.vocabservice.config.RabbitMQConfig;
import com.picdict.vocabservice.dto.CategoryViewEvent;
import com.picdict.vocabservice.dto.TopicViewEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsPublisher {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public AnalyticsPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publish category view event asynchronously
     * Fire-and-forget pattern - no waiting for response
     */
    @Async
    public void publishCategoryView(Long categoryId, String categoryName) {
        try {
            CategoryViewEvent event = new CategoryViewEvent(categoryId, categoryName);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ANALYTICS_EXCHANGE,
                    RabbitMQConfig.CATEGORY_VIEW_ROUTING_KEY,
                    event);
            logger.debug("Published category view event: categoryId={}, categoryName={}",
                    categoryId, categoryName);
        } catch (Exception e) {
            // Log error but don't fail the request
            logger.error("Failed to publish category view event: categoryId={}", categoryId, e);
        }
    }

    /**
     * Publish topic view event asynchronously
     * Fire-and-forget pattern - no waiting for response
     */
    @Async
    public void publishTopicView(Long topicId, String topicName, Long categoryId, String categoryName) {
        try {
            TopicViewEvent event = new TopicViewEvent(topicId, topicName, categoryId, categoryName);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ANALYTICS_EXCHANGE,
                    RabbitMQConfig.TOPIC_VIEW_ROUTING_KEY,
                    event);
            logger.debug("Published topic view event: topicId={}, topicName={}",
                    topicId, topicName);
        } catch (Exception e) {
            // Log error but don't fail the request
            logger.error("Failed to publish topic view event: topicId={}", topicId, e);
        }
    }
}
