package com.example.tour_service.Repository;

import com.example.tour_service.Model.TourDuration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TourDurationRepository extends JpaRepository<TourDuration, Long> {
    List<TourDuration> findByTourId(Long tourId);

    long countByTourId(Long tourId);
}
