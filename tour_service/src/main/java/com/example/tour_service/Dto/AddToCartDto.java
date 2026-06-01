package com.example.tour_service.Dto;

public class AddToCartDto {
    private Long tourId;
    private String tourName;
    private Double price;

    public AddToCartDto() {
    }

    public AddToCartDto(Long tourId, String tourName, Double price) {
        this.tourId = tourId;
        this.tourName = tourName;
        this.price = price;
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
