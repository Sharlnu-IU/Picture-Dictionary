package com.picdict.analyticsservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Queue names
    public static final String CATEGORY_VIEW_QUEUE = "analytics.category.view";
    public static final String TOPIC_VIEW_QUEUE = "analytics.topic.view";

    // Exchange name
    public static final String ANALYTICS_EXCHANGE = "analytics-exchange";

    // Routing keys
    public static final String CATEGORY_VIEW_ROUTING_KEY = "analytics.category.view";
    public static final String TOPIC_VIEW_ROUTING_KEY = "analytics.topic.view";

    // Dead Letter Queue
    public static final String DLQ_NAME = "analytics.dlq";

    /**
     * Message converter for JSON serialization
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate with JSON message converter
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    /**
     * Analytics exchange (Topic Exchange)
     */
    @Bean
    public TopicExchange analyticsExchange() {
        return new TopicExchange(ANALYTICS_EXCHANGE, true, false);
    }

    /**
     * Category view queue
     */
    @Bean
    public Queue categoryViewQueue() {
        return QueueBuilder.durable(CATEGORY_VIEW_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", DLQ_NAME)
                .build();
    }

    /**
     * Topic view queue
     */
    @Bean
    public Queue topicViewQueue() {
        return QueueBuilder.durable(TOPIC_VIEW_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", DLQ_NAME)
                .build();
    }

    /**
     * Dead Letter Queue for failed messages
     */
    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ_NAME).build();
    }

    /**
     * Bind category view queue to exchange
     */
    @Bean
    public Binding categoryViewBinding() {
        return BindingBuilder
                .bind(categoryViewQueue())
                .to(analyticsExchange())
                .with(CATEGORY_VIEW_ROUTING_KEY);
    }

    /**
     * Bind topic view queue to exchange
     */
    @Bean
    public Binding topicViewBinding() {
        return BindingBuilder
                .bind(topicViewQueue())
                .to(analyticsExchange())
                .with(TOPIC_VIEW_ROUTING_KEY);
    }
}
