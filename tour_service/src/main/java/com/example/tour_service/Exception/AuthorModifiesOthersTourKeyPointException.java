package com.example.tour_service.Exception;

public class AuthorModifiesOthersTourKeyPointException extends RuntimeException {
    public AuthorModifiesOthersTourKeyPointException() { super("Autor ne sme da modifikuje kljucne tacke iz tudjih tura!"); }
}
