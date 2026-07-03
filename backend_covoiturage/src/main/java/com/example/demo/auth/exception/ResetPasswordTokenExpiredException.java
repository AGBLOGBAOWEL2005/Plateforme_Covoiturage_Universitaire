package com.example.demo.auth.exception;

public class ResetPasswordTokenExpiredException extends RuntimeException {
    public ResetPasswordTokenExpiredException(String message) {
        super(message);
    }
}
