package com.example.tour_service.Exception;

public class CartIsEmptyException extends RuntimeException {
    public CartIsEmptyException(){super("Korpa je prazna.");}
}
