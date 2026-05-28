package com.example.tour_service.Dto;

public class OrderItemDto {
    private Long id;
    private Long tourId;
    private String tourName;
    private Double price;

    public OrderItemDto() {
    }

    public OrderItemDto(Long id, Long tourId, String tourName, Double price) {
        this.id = id;
        this.tourId = tourId;
        this.tourName = tourName;
        this.price = price;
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

    public String getTourName() {
        return tourName;
    }

    public void setTourName(String tourName) {
        this.tourName = tourName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
