package com.fundoonotes.exception;

// 400: the action is not allowed in the current state
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
