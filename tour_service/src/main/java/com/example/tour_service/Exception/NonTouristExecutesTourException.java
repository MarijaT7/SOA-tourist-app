package com.example.tour_service.Exception;

public class NonTouristExecutesTourException extends RuntimeException {
    public NonTouristExecutesTourException() { super("Samo turisti mogu da kreiraju izvedbe ture!"); }
}
