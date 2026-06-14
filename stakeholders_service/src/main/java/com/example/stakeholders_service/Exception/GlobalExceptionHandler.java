package com.example.stakeholders_service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFoundException(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(AdminProfileAccessException.class)
    public ResponseEntity<String> handleAdminProfileAccessException(AdminProfileAccessException ad){
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ad.getMessage());
    }

    @ExceptionHandler(AdminBlocksOtherAdminException.class)
    public ResponseEntity<String> handleAdminBlocksOtherAdminException(AdminBlocksOtherAdminException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(BlockedProfileBlockingException.class)
    public ResponseEntity<String> handleBlockedProfileBlockingException(BlockedProfileBlockingException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(BlockedProfileAccessException.class)
    public ResponseEntity<String> handleBlockedProfileAccessException(BlockedProfileAccessException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(NonAdminProfileAccessException.class)
    public ResponseEntity<String> handleNonAdminProfileAccessException(NonAdminProfileAccessException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
    }

    @ExceptionHandler(NonAdminProfileBlockingException.class)
    public ResponseEntity<String> handleNonAdminProfileBlockingException(NonAdminProfileBlockingException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(NonAdminProfileUnBlockingException.class)
    public ResponseEntity<String> handleUserNotFound(NonAdminProfileUnBlockingException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(UserNotTouristException.class)
    public ResponseEntity<String> handleUserNotTouristException(UserNotTouristException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<String> handleUsernameNotFoundException(UsernameNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(UnBlockedProfileUnBlockingException.class)
    public ResponseEntity<String> handleUnBlockedProfileUnBlockingException(UnBlockedProfileUnBlockingException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }
}
