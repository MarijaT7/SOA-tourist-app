package com.example.stakeholders_service.Exception;

public class UnBlockedProfileUnBlockingException extends RuntimeException{
    public UnBlockedProfileUnBlockingException() { super("Nije moguce odblokirati vec odblokiran nalog korisnika."); }
}
