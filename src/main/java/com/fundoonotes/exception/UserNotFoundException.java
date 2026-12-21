package com.fundoonotes.exception;

// 404: no user with this email or id
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
