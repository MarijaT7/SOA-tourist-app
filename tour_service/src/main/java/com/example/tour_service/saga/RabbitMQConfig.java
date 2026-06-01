package com.example.tour_service.saga;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String REVIEW_VALIDATED_QUEUE = "review.validated";
    public static final String REVIEW_REJECTED_QUEUE  = "review.rejected";

    @Bean
    public Queue reviewValidatedQueue() {
        return new Queue(REVIEW_VALIDATED_QUEUE, true);
    }

    @Bean
    public Queue reviewRejectedQueue() {
        return new Queue(REVIEW_REJECTED_QUEUE, true);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
