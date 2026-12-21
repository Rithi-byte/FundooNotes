package com.fundoonotes.exception;

// 401: wrong password
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
