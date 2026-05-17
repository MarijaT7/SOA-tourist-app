package com.example.tour_service.Exception;

public class AuthorDeletesOthersTourKeyPointException extends RuntimeException {
    public AuthorDeletesOthersTourKeyPointException() { super("Autor ne sme da modifikuje kljucne tacke iz tudjih tura!"); }
}
