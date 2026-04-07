package com.example.stakeholders_service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(AdminProfileAccessException.class)
    public ResponseEntity<String> handleAdminProfileAccess(AdminProfileAccessException ad){
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ad.getMessage());
    }
}
