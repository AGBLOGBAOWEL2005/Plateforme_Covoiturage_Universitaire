package com.example.demo.exception;

public class InsufficientPlacesException extends RuntimeException {
    public InsufficientPlacesException(String message) {
        super(message);
    }
}
