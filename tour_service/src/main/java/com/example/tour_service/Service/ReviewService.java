package com.example.tour_service.Service;

import com.example.tour_service.Dto.CreateReviewDto;
import com.example.tour_service.Dto.ReviewResponseDto;
import com.example.tour_service.Dto.TouristProfileDto;
import com.example.tour_service.Model.Review;
import com.example.tour_service.Repository.ReviewRepository;
import com.example.tour_service.Repository.TourRepository;
import com.example.tour_service.saga.ReviewSagaPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

    private final ReviewRepository reviewRepository;
    private final TourRepository tourRepository;
    private final ReviewSagaPublisher sagaPublisher;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ReviewService(ReviewRepository reviewRepository,
                         TourRepository tourRepository,
                         ReviewSagaPublisher sagaPublisher) {
        this.reviewRepository = reviewRepository;
        this.tourRepository = tourRepository;
        this.sagaPublisher = sagaPublisher;
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
    }

    public ReviewResponseDto createReview(Long userId, Long tourId, CreateReviewDto dto) {
        if (dto.getScore() == null || dto.getScore() < 1 || dto.getScore() > 5) {
            throw new IllegalArgumentException("Score must be between 1 and 5");
        }

        tourRepository.findById(tourId).orElseThrow(() -> new RuntimeException("Tour not found"));

        reviewRepository.findByTourIdAndUserId(tourId, userId).ifPresent(r -> {
            throw new RuntimeException("You have already posted your review");
        });

        Review review = new Review();
        review.setTourId(tourId);
        review.setUserId(userId);
        review.setScore(dto.getScore());
        review.setComment(dto.getComment());
        review.setTourDate(dto.getTourDate());
        review.setPostedAt(LocalDateTime.now());
        review.setPictures(dto.getPictures());

        Review saved = reviewRepository.save(review);

        TouristProfileDto tourist = validateAndFetchTourist(userId, saved.getId(), tourId);

        return toResponseDto(saved, tourist);
    }

    private TouristProfileDto validateAndFetchTourist(Long userId, Long reviewId, Long tourId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://stakeholder-service:8081/internal/users/tourists/" + userId))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                log.warn("SAGA: Tourist {} not found, rejecting review {}", userId, reviewId);
                sagaPublisher.publishRejected(reviewId, userId, tourId);
                throw new RuntimeException("Tourist not found, review rejected");
            }

            if (response.statusCode() != 200) {
                log.warn("SAGA: Stakeholder service returned {}, rejecting review {}", response.statusCode(), reviewId);
                sagaPublisher.publishRejected(reviewId, userId, tourId);
                throw new RuntimeException("Failed to validate tourist, review rejected");
            }

            TouristProfileDto tourist = objectMapper.readValue(response.body(), TouristProfileDto.class);

            if (tourist.isBlocked()) {
                log.warn("SAGA: Tourist {} is blocked, rejecting review {}", userId, reviewId);
                sagaPublisher.publishRejected(reviewId, userId, tourId);
                throw new RuntimeException("Tourist is blocked, review rejected");
            }

            log.info("SAGA: Tourist {} validated, publishing review.validated for review {}", userId, reviewId);
            sagaPublisher.publishValidated(reviewId, userId, tourId);

            return tourist;

        } catch (IOException | InterruptedException e) {
            log.error("SAGA: Failed to reach stakeholder service: {}", e.getMessage());
            sagaPublisher.publishRejected(reviewId, userId, tourId);
            throw new RuntimeException("Failed to reach stakeholder service, review rejected");
        }
    }

    private ReviewResponseDto toResponseDto(Review review, TouristProfileDto tourist) {
        ReviewResponseDto dto = new ReviewResponseDto();
        dto.setId(review.getId());
        dto.setTourId(review.getTourId());
        dto.setScore(review.getScore());
        dto.setComment(review.getComment());
        dto.setTourDate(review.getTourDate());
        dto.setPostedAt(review.getPostedAt());
        dto.setPictures(review.getPictures());
        dto.setTourist(tourist);
        return dto;
    }

    public List<ReviewResponseDto> getReviewsForTour(Long tourId) {
        return reviewRepository.findByTourId(tourId).stream()
                .map(review -> toResponseDto(review, fetchTouristProfile(review.getUserId())))
                .collect(Collectors.toList());
    }

    private TouristProfileDto fetchTouristProfile(Long userId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://stakeholder-service:8081/internal/users/tourists/" + userId))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to fetch tourist profile, status: " + response.statusCode());
            }

            return objectMapper.readValue(response.body(), TouristProfileDto.class);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Failed to reach stakeholder service: " + e.getMessage());
        }
    }
}
