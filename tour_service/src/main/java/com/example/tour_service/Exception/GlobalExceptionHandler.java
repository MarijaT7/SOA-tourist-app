package com.example.tour_service.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NonGuideUpdatingKeyPointException.class)
    public ResponseEntity<String> handleNonGuideUpdatingKeyPoint(NonGuideUpdatingKeyPointException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }
    @ExceptionHandler(TourPublishValidationException.class)
    public ResponseEntity<String> handleTourNotValid(TourPublishValidationException ex){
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

    @ExceptionHandler(PositionNotFoundException.class)
    public ResponseEntity<String> handleTourExecutionNotFound(PositionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(TouristCanNotSeeOthersPositionsException.class)
    public ResponseEntity<String> handleTouristCanNoSeeOthersTourExecutions(TouristCanNotSeeOthersPositionsException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(NonTouristPositionException.class)
    public ResponseEntity<String> handleNonTouristExecutesTour(NonTouristPositionException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(TouristCanNotUpdateOthersPositionsException.class)
    public ResponseEntity<String> handleTouristCanNotUpdateOtherTourExecutions(TouristCanNotUpdateOthersPositionsException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(TourNotPublished.class)
    public ResponseEntity<String> handleTourNotPublished(TourNotPublished ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(TourAlreadyInCart.class)
    public ResponseEntity<String> handleTourAlreadyInCart(TourAlreadyInCart ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(CartIsEmptyException.class)
    public ResponseEntity<String> handleCartIsEmptyException(CartIsEmptyException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(TourNotAvailbleException.class)
    public ResponseEntity<String> handleTourNotAvailbleException(TourNotAvailbleException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(TouristStartsNonPurchasedTourException.class)
    public ResponseEntity<String> handleTouristStartsNonPurchasedTourException(TouristStartsNonPurchasedTourException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(TouristStartsNonExistingTourException.class)
    public ResponseEntity<String> handleTouristStartsNonExistingTourException(TouristStartsNonExistingTourException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(TouristStartsDraftTourException.class)
    public ResponseEntity<String> handleTouristStartsDraftTourException(TouristStartsDraftTourException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(TourExecutionNotFoundException.class)
    public ResponseEntity<String> handleTourExecutionNotFoundException(TourExecutionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(UserCompletesOthersTourExecution.class)
    public ResponseEntity<String> handleUserCompletesOthersTourExecution(UserCompletesOthersTourExecution ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(TourExecutionAlreadyEndedException.class)
    public ResponseEntity<String> handleTourExecutionAlreadyEndedException(TourExecutionAlreadyEndedException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(TourHasNoKeyPointsException.class)
    public ResponseEntity<String> handleTourHasNoKeyPointsException(TourHasNoKeyPointsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
