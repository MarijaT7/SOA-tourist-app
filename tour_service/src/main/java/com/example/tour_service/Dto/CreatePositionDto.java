package com.example.tour_service.Dto;

public class CreatePositionDto {
    private Double currentLongitude;
    private Double currentLatitude;

    public CreatePositionDto() {
    }

    public CreatePositionDto(Double currentLongitude, Double currentLatitude) {
        this.currentLongitude = currentLongitude;
        this.currentLatitude = currentLatitude;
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
