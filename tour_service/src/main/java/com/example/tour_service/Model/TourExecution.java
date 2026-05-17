package com.example.tour_service.Model;

import com.example.tour_service.Enum.Difficulty;
import jakarta.persistence.*;

@Entity
public class TourExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column
    private Long tourId;

    @Column
    private Long touristId;

    @Column
    private Double currentLongitude;

    @Column
    private Double currentLatitude;

    public TourExecution() {
    }

    public TourExecution(Long id, Long tourId, Long touristId, Double currentLongitude, Double currentLatitude) {
        Id = id;
        this.tourId = tourId;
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
