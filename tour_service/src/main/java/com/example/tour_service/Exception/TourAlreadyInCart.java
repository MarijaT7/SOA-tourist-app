package com.example.tour_service.Exception;

public class TourAlreadyInCart extends  RuntimeException{
    public TourAlreadyInCart() {super("Tura je već u korpi.");}
}
