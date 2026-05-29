package com.example.tour_service.Dto;

import com.example.tour_service.Enum.TransportType;

public class TourDurationDto {
    private Long tourId;
    private TransportType transportType;
    private Integer durationMinutes;

    public TourDurationDto() {}

    public TourDurationDto(Long tourId, TransportType transportType, Integer durationMinutes) {
        this.tourId = tourId;
        this.transportType = transportType;
        this.durationMinutes = durationMinutes;
    }

    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }

    public TransportType getTransportType() { return transportType; }
    public void setTransportType(TransportType transportType) { this.transportType = transportType; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
}

