package com.example.tour_service.Exception;

public class TouristCanNotSeeOthersTourExecutionsException extends RuntimeException {
    public TouristCanNotSeeOthersTourExecutionsException() { super("Turista moze da gleda samo u svoje izvedbe ture!"); }
}
