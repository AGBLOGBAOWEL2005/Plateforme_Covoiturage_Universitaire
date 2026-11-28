package com.example.demo.exception;

import com.example.demo.auth.exception.ResetPasswordTokenExpiredException;
import com.example.demo.auth.exception.ResetPasswordTokenInvalidException;
import com.example.demo.auth.exception.TwoFactorCodeExpiredException;
import com.example.demo.auth.exception.TwoFactorCodeInvalidException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<java.util.Map<String,String>> handleValidation(org.springframework.web.bind.MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField() + ": " + e.getDefaultMessage()).collect(java.util.stream.Collectors.joining(" ; "));
        return ResponseEntity.badRequest().body(java.util.Map.of("message",message));
    }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<java.util.Map<String,String>> handleConflict(org.springframework.dao.DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of("message", "Conflit de données ou enregistrement déjà existant."));
    }

    @ExceptionHandler(EmailDejaUtiliseException.class)
    public ResponseEntity<String> handleEmailDejaUtilise(
            EmailDejaUtiliseException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ResponseEntity<String> handleIdentifiantsInvalides(
            IdentifiantsInvalidesException ex){

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ex.getMessage());
    }

    @ExceptionHandler(CompteBloqueException.class)
    public ResponseEntity<String> handleCompteBloque(
            CompteBloqueException ex) {

        return  ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ex.getMessage());
    }

    @ExceptionHandler(UtilisateurIntrouvableException.class)
    public  ResponseEntity<String> handleUtilisateurIntrouvable(UtilisateurIntrouvableException ex){

        return  ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ex.getMessage());
    }

    @ExceptionHandler({TwoFactorCodeInvalidException.class, ResetPasswordTokenInvalidException.class})
    public ResponseEntity<String> handleInvalidToken(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler({TwoFactorCodeExpiredException.class, ResetPasswordTokenExpiredException.class})
    public ResponseEntity<String> handleExpiredToken(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.GONE)
                .body(ex.getMessage());
    }

    @ExceptionHandler(TrajetIntrouvableException.class)
    public ResponseEntity<String> handleTrajetIntrouvable(TrajetIntrouvableException ex){
        return  ResponseEntity
                .status(HttpStatus.NOT_ACCEPTABLE)
                .body(ex.getMessage());
    }

    @ExceptionHandler(MailNonValideException.class)
    public ResponseEntity<String> handleMailNonValide(MailNonValideException ex){
        return  ResponseEntity
                .status(HttpStatus.NOT_ACCEPTABLE)
                .body(ex.getMessage());
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<String> handleForbiddenOperation(ForbiddenOperationException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler(InsufficientPlacesException.class)
    public ResponseEntity<String> handleInsufficientPlaces(InsufficientPlacesException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(DuplicateMatriculeException.class)
    public ResponseEntity<String> handleDuplicateMatricule(DuplicateMatriculeException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(NoVehicleException.class)
    public ResponseEntity<String> handleNoVehicle(NoVehicleException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(ReservationAlreadyExistsException.class)
    public ResponseEntity<String> handleReservationAlreadyExists(ReservationAlreadyExistsException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(ReservationAlreadyProcessedException.class)
    public ResponseEntity<String> handleReservationAlreadyProcessed(ReservationAlreadyProcessedException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

}