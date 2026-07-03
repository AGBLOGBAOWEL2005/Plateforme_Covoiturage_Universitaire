package com.example.demo.auth.exception;

public class TwoFactorCodeInvalidException extends RuntimeException {
    public TwoFactorCodeInvalidException(String message) {
        super(message);
    }
}
