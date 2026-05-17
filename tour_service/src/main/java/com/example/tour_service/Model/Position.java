package com.example.tour_service.Model;

import jakarta.persistence.*;

@Entity
public class Position {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column
    private Long touristId;

    @Column
    private Double currentLongitude;

    @Column
    private Double currentLatitude;

    public Position() {
    }

    public Position(Long id, Long touristId, Double currentLongitude, Double currentLatitude) {
        Id = id;
        this.touristId = touristId;
        this.currentLongitude = currentLongitude;
        this.currentLatitude = currentLatitude;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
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
