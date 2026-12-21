package com.fundoonotes.exception;

// 409: the email is already registered
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
