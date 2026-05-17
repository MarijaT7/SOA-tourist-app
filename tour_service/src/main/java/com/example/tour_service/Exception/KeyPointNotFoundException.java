package com.example.tour_service.Exception;

public class KeyPointNotFoundException extends RuntimeException {
    public KeyPointNotFoundException(Long keyPointId) { super("Kljucna tacka sa ID=" + keyPointId + " ne postoji!"); }
}
