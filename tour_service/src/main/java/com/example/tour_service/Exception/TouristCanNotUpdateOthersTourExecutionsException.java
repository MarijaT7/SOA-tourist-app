package com.example.tour_service.Exception;

public class TouristCanNotUpdateOthersTourExecutionsException extends RuntimeException {
    public TouristCanNotUpdateOthersTourExecutionsException() { super("Ne mozete menjati tudju izvedbu ture!"); }
}
