package com.example.tour_service.Exception;

public class TourNotFoundException extends RuntimeException {
    public TourNotFoundException(Long tourId) { super("Tura sa ID=" + tourId + " ne postoji!"); }
}
