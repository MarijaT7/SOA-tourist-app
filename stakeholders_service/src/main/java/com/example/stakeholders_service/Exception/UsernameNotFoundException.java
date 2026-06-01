package com.example.stakeholders_service.Exception;

public class UsernameNotFoundException extends RuntimeException {
    public UsernameNotFoundException(String username) {super("Korisnik sa korisnickim imenom " + username + " nije pronađen");}
}
