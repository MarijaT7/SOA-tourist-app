package com.example.tour_service.Exception;

public class NonGuideDeletingKeyPointException extends RuntimeException {
    public NonGuideDeletingKeyPointException() { super("Samo vodici mogu menjati kljucne tacke!"); }
}
