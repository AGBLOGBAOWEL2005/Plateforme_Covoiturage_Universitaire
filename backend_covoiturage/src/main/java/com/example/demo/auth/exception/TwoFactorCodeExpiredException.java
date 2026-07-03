package com.example.demo.auth.exception;

public class TwoFactorCodeExpiredException extends RuntimeException {
    public TwoFactorCodeExpiredException(String message) {
        super(message);
    }
}
