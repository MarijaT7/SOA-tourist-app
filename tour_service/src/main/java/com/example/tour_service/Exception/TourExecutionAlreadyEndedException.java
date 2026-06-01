package com.example.tour_service.Exception;

public class TourExecutionAlreadyEndedException extends RuntimeException {
    public TourExecutionAlreadyEndedException(Long tourExecutionId) { super("Izvrsavanje ture sa ID=" + tourExecutionId + " je vec zavrseno!"); }
}
