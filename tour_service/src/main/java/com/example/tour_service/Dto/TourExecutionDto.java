package com.example.tour_service.Dto;

public class TourExecutionDto {
    private Long id;
    private Long tourId;
    private Long touristId;
    private Double currentLongitude;
    private Double currentLatitude;

    public TourExecutionDto() {
    }

    public TourExecutionDto(Long id, Long tourId, Long touristId, Double currentLongitude, Double currentLatitude) {
        this.id = id;
        this.tourId = tourId;
        this.touristId = touristId;
        this.currentLongitude = currentLongitude;
        this.currentLatitude = currentLatitude;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTourId() {
        return tourId;
    }

    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }

    public Long getTouristId() {
        return touristId;
    }

    public void setTouristId(Long touristId) {
        this.touristId = touristId;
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
