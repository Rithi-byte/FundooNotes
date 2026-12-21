package com.fundoonotes.exception;

// 401: token missing, changed, expired or logged out
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String message) {
        super(message);
    }
}
