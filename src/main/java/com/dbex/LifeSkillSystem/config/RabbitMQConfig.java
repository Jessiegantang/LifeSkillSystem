package com.dbex.LifeSkillSystem.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // --- Test Queue and Exchange ---
    public static final String TEST_EXCHANGE = "test.direct.exchange";
    public static final String TEST_QUEUE = "test.queue";
    public static final String TEST_ROUTING_KEY = "test.routing.key";

    // --- Business Queues and Exchanges (Skeleton for future stages) ---
    public static final String CONTENT_TOPIC_EXCHANGE = "content.topic.exchange";
    public static final String CONTENT_REVIEW_QUEUE = "content.review.queue";
    public static final String CONTENT_AUDIT_ROUTING_KEY = "content.audit";

    public static final String CONTENT_VIEW_QUEUE = "content.view.queue";
    public static final String CONTENT_VIEW_ROUTING_KEY = "content.view";

    public static final String CREATOR_DIRECT_EXCHANGE = "creator.direct.exchange";
    public static final String CREATOR_APPLICATION_QUEUE = "creator.application.queue";
    public static final String CREATOR_APPROVE_ROUTING_KEY = "creator.approve";

    // --- Notification Business Queues and Exchanges ---
    public static final String NOTIFICATION_DIRECT_EXCHANGE = "notification.direct.exchange";
    public static final String NOTIFICATION_QUEUE = "message.notification.queue";
    public static final String NOTIFICATION_ROUTING_KEY = "system.notify";

    // --- Operation Log Business Queues and Exchanges ---
    public static final String OPERATION_LOG_EXCHANGE = "operation.log.exchange";
    public static final String OPERATION_LOG_QUEUE = "operation.log.queue";
    public static final String OPERATION_LOG_ROUTING_KEY = "admin.operation.log";

    // --- ES Synchronization Business Queues and Exchanges ---
    public static final String ES_SYNC_EXCHANGE = "es.sync.exchange";
    public static final String ES_SYNC_CONTENT_QUEUE = "es.sync.content.queue";
    public static final String ES_SYNC_CONTENT_ROUTING_KEY = "es.sync.content";

    // --- Message Converter for JSON ---
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // --- Declarations ---
    @Bean
    public Queue testQueue() {
        return new Queue(TEST_QUEUE, true); // durable = true
    }

    @Bean
    public DirectExchange testExchange() {
        return new DirectExchange(TEST_EXCHANGE, true, false); // durable, autoDelete
    }

    @Bean
    public Binding testBinding(Queue testQueue, DirectExchange testExchange) {
        return BindingBuilder.bind(testQueue).to(testExchange).with(TEST_ROUTING_KEY);
    }

    // --- Content Business Declarations ---
    @Bean
    public TopicExchange contentTopicExchange() {
        return new TopicExchange(CONTENT_TOPIC_EXCHANGE, true, false);
    }

    @Bean
    public Queue contentReviewQueue() {
        return new Queue(CONTENT_REVIEW_QUEUE, true);
    }

    @Bean
    public Binding contentReviewBinding(Queue contentReviewQueue, TopicExchange contentTopicExchange) {
        return BindingBuilder.bind(contentReviewQueue).to(contentTopicExchange).with(CONTENT_AUDIT_ROUTING_KEY);
    }

    @Bean
    public Queue contentViewQueue() {
        return new Queue(CONTENT_VIEW_QUEUE, true);
    }

    @Bean
    public Binding contentViewBinding(Queue contentViewQueue, TopicExchange contentTopicExchange) {
        return BindingBuilder.bind(contentViewQueue).to(contentTopicExchange).with(CONTENT_VIEW_ROUTING_KEY);
    }

    // --- Creator Business Declarations ---
    @Bean
    public DirectExchange creatorDirectExchange() {
        return new DirectExchange(CREATOR_DIRECT_EXCHANGE, true, false);
    }

    @Bean
    public Queue creatorApplicationQueue() {
        return new Queue(CREATOR_APPLICATION_QUEUE, true);
    }

    @Bean
    public Binding creatorApplicationBinding(Queue creatorApplicationQueue, DirectExchange creatorDirectExchange) {
        return BindingBuilder.bind(creatorApplicationQueue).to(creatorDirectExchange).with(CREATOR_APPROVE_ROUTING_KEY);
    }

    // --- Notification Business Declarations ---
    @Bean
    public DirectExchange notificationDirectExchange() {
        return new DirectExchange(NOTIFICATION_DIRECT_EXCHANGE, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, DirectExchange notificationDirectExchange) {
        return BindingBuilder.bind(notificationQueue).to(notificationDirectExchange).with(NOTIFICATION_ROUTING_KEY);
    }

    // --- Operation Log Business Declarations ---
    @Bean
    public DirectExchange operationLogExchange() {
        return new DirectExchange(OPERATION_LOG_EXCHANGE, true, false);
    }

    @Bean
    public Queue operationLogQueue() {
        return new Queue(OPERATION_LOG_QUEUE, true);
    }

    @Bean
    public Binding operationLogBinding(Queue operationLogQueue, DirectExchange operationLogExchange) {
        return BindingBuilder.bind(operationLogQueue).to(operationLogExchange).with(OPERATION_LOG_ROUTING_KEY);
    }

    // --- ES Synchronization Declarations ---
    @Bean
    public TopicExchange esSyncExchange() {
        return new TopicExchange(ES_SYNC_EXCHANGE, true, false);
    }

    @Bean
    public Queue esSyncContentQueue() {
        return new Queue(ES_SYNC_CONTENT_QUEUE, true);
    }

    @Bean
    public Binding esSyncContentBinding(Queue esSyncContentQueue, TopicExchange esSyncExchange) {
        return BindingBuilder.bind(esSyncContentQueue).to(esSyncExchange).with(ES_SYNC_CONTENT_ROUTING_KEY);
    }
}
