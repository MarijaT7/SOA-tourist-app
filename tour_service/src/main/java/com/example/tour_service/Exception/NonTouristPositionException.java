package com.example.tour_service.Exception;

public class NonTouristPositionException extends RuntimeException {
    public NonTouristPositionException() { super("Samo turisti mogu da kreiraju i pisu svoje pozicije!"); }
}
