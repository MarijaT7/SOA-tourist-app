package com.example.tour_service.Repository;

import com.example.tour_service.Model.KeyPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KeyPointRepository extends JpaRepository<KeyPoint, Long> {
    List<KeyPoint> findByTourId(Long tourId);
    List<KeyPoint> findByTourIdOrderByIdAsc(Long tourId);
    long countByTourId(Long tourId);
}