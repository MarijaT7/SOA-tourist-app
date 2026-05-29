package com.example.tour_service.Repository;

import com.example.tour_service.Enum.Status;
import com.example.tour_service.Model.Tour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

public interface TourRepository extends JpaRepository<Tour, Long> {
    public List<Tour>  getToursByAuthorId(Long userId);
    List<Tour> findByStatus(Status status);
}
