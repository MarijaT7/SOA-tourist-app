package com.example.stakeholders_service.Exception;

public class NonAdminProfileUnBlockingException extends RuntimeException{
    public NonAdminProfileUnBlockingException() { super("Samo administratori smeju da odblokiraju korisnike."); }
}
