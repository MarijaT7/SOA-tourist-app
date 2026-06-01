package com.example.tour_service.Exception;

public class TouristStartsNonPurchasedTourException extends RuntimeException {
    public TouristStartsNonPurchasedTourException(Long userId, Long tourId) { super("Turista sa ID=" + userId + " pokusava da pokrene turu sa ID=" + tourId + " koju nije kupio!"); }
}
