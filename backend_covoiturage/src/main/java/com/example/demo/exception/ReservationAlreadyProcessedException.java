package com.example.demo.exception;

public class ReservationAlreadyProcessedException extends RuntimeException {
    public ReservationAlreadyProcessedException(String message) {
        super(message);
    }
}
