package com.example.tour_service.Dto;

import com.example.tour_service.Model.KeyPoint;

public class KeyPointDto {
    private Long id;
    private Long tourId;
    private String name;
    private String description;
    private String imageUrl;
    private Double latitude;
    private Double longitude;

    public KeyPointDto() {
    }

    public KeyPointDto(Long id, Long tourId, String name, String description, String imageUrl, Double latitude, Double longitude) {
        this.id = id;
        this.tourId = tourId;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public static KeyPointDto fromKeyPoint(KeyPoint keyPoint) {
        return new KeyPointDto(
                keyPoint.getId(),
                keyPoint.getTourId(),
                keyPoint.getName(),
                keyPoint.getDescription(),
                keyPoint.getImageUrl(),
                keyPoint.getLatitude(),
                keyPoint.getLongitude()
        );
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
