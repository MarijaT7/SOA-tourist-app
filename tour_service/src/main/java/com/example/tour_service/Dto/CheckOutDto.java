package com.example.tour_service.Dto;

import java.util.List;

public class CheckOutDto {
    private Long cartId;
    private List<Long> itemIds;

    public CheckOutDto() {
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public List<Long> getItemIds() {
        return itemIds;
    }

    public void setItemIds(List<Long> itemIds) {
        this.itemIds = itemIds;
    }
}
