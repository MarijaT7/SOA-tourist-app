package com.example.tour_service.Exception;

public class TouristStartsDraftTourException extends RuntimeException {
    public TouristStartsDraftTourException(Long userId, Long tourId) { super("Turista sa ID=" + userId + " pokusava da pokrene turu sa ID=" + tourId + " koja je u DRAFT fazi!"); }
}
