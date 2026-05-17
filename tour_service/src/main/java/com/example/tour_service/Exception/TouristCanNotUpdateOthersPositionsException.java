package com.example.tour_service.Exception;

public class TouristCanNotUpdateOthersPositionsException extends RuntimeException {
    public TouristCanNotUpdateOthersPositionsException() { super("Ne mozete menjati tudju poziciju!"); }
}
