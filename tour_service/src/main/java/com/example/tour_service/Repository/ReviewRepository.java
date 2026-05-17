package com.example.tour_service.Repository;

import com.example.tour_service.Model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByTourId(Long tourId);
    Optional<Review> findByTourIdAndUserId(Long tourId, Long userId);
}