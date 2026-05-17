package com.example.tour_service.Service;

import com.example.tour_service.Dto.CreateReviewDto;
import com.example.tour_service.Dto.ReviewResponseDto;
import com.example.tour_service.Dto.TouristProfileDto;
import com.example.tour_service.Model.Review;
import com.example.tour_service.Repository.ReviewRepository;
import com.example.tour_service.Repository.TourRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final ReviewRepository reviewRepository;
    private final TourRepository tourRepository;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ReviewService(ReviewRepository reviewRepository, TourRepository tourRepository){
        this.reviewRepository = reviewRepository;
        this.tourRepository = tourRepository;
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
    }

    public ReviewResponseDto createReview(Long userId, Long tourId, CreateReviewDto dto){
        if(dto.getScore() == null || dto.getScore() < 1 || dto.getScore() > 5){
            throw new IllegalArgumentException("Score must be between 1 and 5");
        }

        tourRepository.findById(tourId).orElseThrow(()->new RuntimeException("Tour not found"));

        reviewRepository.findByTourIdAndUserId(tourId, userId).ifPresent(r->{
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

        reviewRepository.save(review);

        TouristProfileDto tourist = fetchTouristProfile(userId);
        return toResponseDto(review, tourist);
    }

    //Separated for better visibillity since I couldn't see anything when it was all in one place
    private ReviewResponseDto toResponseDto(Review review, TouristProfileDto tourist){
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

    private TouristProfileDto fetchTouristProfile(Long userId){
        try{
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://stakeholder-service:8081/internal/users/tourists/" + userId))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to fetch tourist profile, status: " + response.statusCode());
            }

            return objectMapper.readValue(response.body(), TouristProfileDto.class);
        } catch(IOException | InterruptedException e){
            throw new RuntimeException("Failed to reach stakeholder service: " + e.getMessage());
        }
    }
}
