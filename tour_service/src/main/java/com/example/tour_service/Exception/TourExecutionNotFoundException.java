package com.example.tour_service.Exception;

public class TourExecutionNotFoundException extends RuntimeException {
    public TourExecutionNotFoundException(Long tourExecutionId) { super("Izvrsavanje ture sa ID=" + tourExecutionId + " ne postoji!"); }
}
