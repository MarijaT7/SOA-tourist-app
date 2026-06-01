package com.example.tour_service.Dto;

import com.example.tour_service.Enum.TourExecutionStatus;
import com.example.tour_service.Model.TourExecution;

public class TourExecutionEndedDto {
    private Long id;
    private Long touristId;
    private Long tourId;
    private TourExecutionStatus status;

    public TourExecutionEndedDto(Long id, Long touristId, Long tourId, TourExecutionStatus status) {
        this.id = id;
        this.touristId = touristId;
        this.tourId = tourId;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTouristId() {
        return touristId;
    }

    public void setTouristId(Long touristId) {
        this.touristId = touristId;
    }

    public Long getTourId() {
        return tourId;
    }

    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }

    public TourExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(TourExecutionStatus status) {
        this.status = status;
    }
}
