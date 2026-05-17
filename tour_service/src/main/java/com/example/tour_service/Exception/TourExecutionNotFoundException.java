package com.example.tour_service.Exception;

public class TourExecutionNotFoundException extends RuntimeException {
    public TourExecutionNotFoundException(Long tourExecutionId) { super("Izvedba ture sa ID=" + tourExecutionId + " ne postoji!"); }
}
