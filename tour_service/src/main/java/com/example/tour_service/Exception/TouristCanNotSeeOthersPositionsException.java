package com.example.tour_service.Exception;

public class TouristCanNotSeeOthersPositionsException extends RuntimeException {
    public TouristCanNotSeeOthersPositionsException() { super("Turista moze da gleda samo u svoju poziciju!"); }
}
