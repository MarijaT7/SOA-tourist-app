package com.example.tour_service.saga;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class ReviewSagaPublisher {

    private final RabbitTemplate rabbitTemplate;

    public ReviewSagaPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishValidated(Long reviewId, Long userId, Long tourId) {
        ReviewSagaEvent event = new ReviewSagaEvent(reviewId, userId, tourId);
        rabbitTemplate.convertAndSend(RabbitMQConfig.REVIEW_VALIDATED_QUEUE, event);
    }

    public void publishRejected(Long reviewId, Long userId, Long tourId) {
        ReviewSagaEvent event = new ReviewSagaEvent(reviewId, userId, tourId);
        rabbitTemplate.convertAndSend(RabbitMQConfig.REVIEW_REJECTED_QUEUE, event);
    }
}
