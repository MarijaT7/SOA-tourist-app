package com.example.tour_service.Exception;

public class TourHasNoKeyPointsException extends RuntimeException {
    public TourHasNoKeyPointsException(Long tourId) { super("Tura sa ID=" + tourId + " nema nijednu kljucnu tacku!"); }
}
