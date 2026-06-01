package com.example.tour_service.Dto;

import java.util.List;

public class CheckOutResponseDto {
    private List<TourPurchaseTokenDto> tokens;
    private Double totalPrice;
    private boolean success;
    private String message;

    public CheckOutResponseDto() {
    }

    public List<TourPurchaseTokenDto> getTokens() {
        return tokens;
    }

    public void setTokens(List<TourPurchaseTokenDto> tokens) {
        this.tokens = tokens;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
