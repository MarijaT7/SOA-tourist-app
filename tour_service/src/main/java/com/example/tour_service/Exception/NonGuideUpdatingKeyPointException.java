package com.example.tour_service.Exception;

public class NonGuideUpdatingKeyPointException extends RuntimeException {
    public NonGuideUpdatingKeyPointException() { super("Samo vodici mogu menjati kljucne tacke!"); }
}
