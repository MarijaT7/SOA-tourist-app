package com.example.tour_service.Dto;

public class PositionDto {
    private Long id;
    private Long touristId;
    private Double currentLongitude;
    private Double currentLatitude;

    public PositionDto() {
    }

    public PositionDto(Long id, Long touristId, Double currentLongitude, Double currentLatitude) {
        this.id = id;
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
