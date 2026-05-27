package com.example.tour_service.Exception;

//kad tura nema uslove da bude objavljena
public class TourPublishValidationException extends RuntimeException{
    public TourPublishValidationException() {
        super("Tura nije validna za objavu");
    }

}
