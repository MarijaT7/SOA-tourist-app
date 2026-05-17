package com.example.tour_service.Dto;

public class CreateTourExecutionDto {
    private Long tourId;
    private Double currentLongitude;
    private Double currentLatitude;

    public CreateTourExecutionDto() {
    }

    public CreateTourExecutionDto(Long tourId, Double currentLongitude, Double currentLatitude) {
        this.tourId = tourId;
        this.currentLongitude = currentLongitude;
        this.currentLatitude = currentLatitude;
    }

    public Long getTourId() {
        return tourId;
    }

    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }

    public Double getCurrentLongitude() {
        return currentLongitude;
    }

    public void setCurrentLongitude(Double currentLongitude) {
        this.currentLongitude = currentLongitude;
    }

    public Double getCurrentLatitude() {
        return currentLatitude;
    }

    public void setCurrentLatitude(Double currentLatitude) {
        this.currentLatitude = currentLatitude;
    }
}
