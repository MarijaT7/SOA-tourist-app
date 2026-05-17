package com.example.tour_service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NonGuideUpdatingKeyPointException.class)
    public ResponseEntity<String> handleNonGuideUpdatingKeyPoint(NonGuideUpdatingKeyPointException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(KeyPointNotFoundException.class)
    public ResponseEntity<String> handleKeyPointNotFound(KeyPointNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(TourNotFoundException.class)
    public ResponseEntity<String> handleTourNotFound(TourNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(AuthorModifiesOthersTourKeyPointException.class)
    public ResponseEntity<String> handleAuthorModifiesOthersTourKeyPoint(AuthorModifiesOthersTourKeyPointException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(NonGuideDeletingKeyPointException.class)
    public ResponseEntity<String> handleNonGuideDeletingKeyPoint(NonGuideDeletingKeyPointException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(AuthorDeletesOthersTourKeyPointException.class)
    public ResponseEntity<String> handleAuthorDeletesOthersTourKeyPoint(AuthorDeletesOthersTourKeyPointException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(TourExecutionNotFoundException.class)
    public ResponseEntity<String> handleTourExecutionNotFound(TourExecutionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(TouristCanNotSeeOthersTourExecutionsException.class)
    public ResponseEntity<String> handleTouristCanNoSeeOthersTourExecutions(TouristCanNotSeeOthersTourExecutionsException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(NonTouristExecutesTourException.class)
    public ResponseEntity<String> handleNonTouristExecutesTour(NonTouristExecutesTourException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(TouristCanNotUpdateOthersTourExecutionsException.class)
    public ResponseEntity<String> handleTouristCanNotUpdateOtherTourExecutions(TouristCanNotUpdateOthersTourExecutionsException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }
}
