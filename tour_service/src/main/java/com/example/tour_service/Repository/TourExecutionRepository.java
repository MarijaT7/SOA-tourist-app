package com.example.tour_service.Repository;

import com.example.tour_service.Model.TourExecution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourExecutionRepository extends JpaRepository<TourExecution, Long> {
}
