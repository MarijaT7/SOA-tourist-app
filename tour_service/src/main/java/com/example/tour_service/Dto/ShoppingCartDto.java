package com.example.tour_service.Dto;

import com.example.tour_service.Model.OrderItem;

import java.util.List;

public class ShoppingCartDto {
    private Long id;
    private Long touristId;
    private List<OrderItemDto> items;
    private Double totalPrice;

    public ShoppingCartDto() {
    }

    public ShoppingCartDto(Long id, Long touristId, List<OrderItemDto> items, Double total){
        this.id = id;
        this.touristId = touristId;
        this.items = items;
        this.totalPrice = total;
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

    public List<OrderItemDto> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDto> items) {
        this.items = items;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }
}
