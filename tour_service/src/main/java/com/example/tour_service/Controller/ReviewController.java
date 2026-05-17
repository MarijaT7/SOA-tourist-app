package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CreateReviewDto;
import com.example.tour_service.Dto.ReviewResponseDto;
import com.example.tour_service.Service.ReviewService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tours/{tourId}/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final JwtUtil jwtUtil;

    public ReviewController(ReviewService reviewService, JwtUtil jwtUtil) {
        this.reviewService = reviewService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public ResponseEntity<?> createReview(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long tourId,
            @RequestBody CreateReviewDto dto) {
        System.out.println("=== CONTROLLER REACHED ===");
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);

        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu ostavljati recenzije.");
        }

        try {
            ReviewResponseDto response = reviewService.createReview(userId, tourId, dto);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getReviews(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long tourId) {
        System.out.println("=== CONTROLLER REACHED ===");
        try {
            List<ReviewResponseDto> reviews = reviewService.getReviewsForTour(tourId);
            return ResponseEntity.ok(reviews);
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}