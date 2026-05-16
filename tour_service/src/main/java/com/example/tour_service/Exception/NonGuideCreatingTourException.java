package com.example.tour_service.Exception;

public class NonGuideCreatingTourException extends RuntimeException{
    public NonGuideCreatingTourException() {super("Samo vodiči mogu da kreiraju ture.");}
}
