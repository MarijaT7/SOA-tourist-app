package com.example.tour_service.saga;

import java.io.Serializable;

public class ReviewSagaEvent implements Serializable {

    private Long reviewId;
    private Long userId;
    private Long tourId;

    public ReviewSagaEvent() {}

    public ReviewSagaEvent(Long reviewId, Long userId, Long tourId) {
        this.reviewId = reviewId;
        this.userId = userId;
        this.tourId = tourId;
    }

    public Long getReviewId() { return reviewId; }
    public void setReviewId(Long reviewId) { this.reviewId = reviewId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }
}
