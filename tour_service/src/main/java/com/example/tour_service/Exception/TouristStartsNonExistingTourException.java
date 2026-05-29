package com.example.tour_service.Exception;

public class TouristStartsNonExistingTourException extends RuntimeException {
    public TouristStartsNonExistingTourException(Long userId, Long tourId) { super("Turista sa ID=" + userId + " pokusava da pokrene turu sa ID=" + tourId + " koja ne postoji!"); }
}
