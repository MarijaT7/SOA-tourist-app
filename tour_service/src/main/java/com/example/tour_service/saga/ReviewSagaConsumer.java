package com.example.tour_service.saga;

import com.example.tour_service.Repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ReviewSagaConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReviewSagaConsumer.class);

    private final ReviewRepository reviewRepository;

    public ReviewSagaConsumer(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.REVIEW_REJECTED_QUEUE)
    public void handleRejected(ReviewSagaEvent event) {
        log.info("SAGA: Received rejection for review {}, rolling back", event.getReviewId());
        try {
            reviewRepository.deleteById(event.getReviewId());
            log.info("SAGA: Successfully rolled back review {}", event.getReviewId());
        } catch (Exception e) {
            log.error("SAGA: Failed to rollback review {}: {}", event.getReviewId(), e.getMessage());
        }
    }
}
