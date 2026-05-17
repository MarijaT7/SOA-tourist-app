package com.example.tour_service.Exception;

public class PositionNotFoundException extends RuntimeException {
    public PositionNotFoundException(Long tourExecutionId) { super("Pozicija sa ID=" + tourExecutionId + " ne postoji!"); }
}
