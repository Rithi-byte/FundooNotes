package com.fundoonotes.exception;

// 409: the user already has a label with this name
public class LabelAlreadyExistsException extends RuntimeException {
    public LabelAlreadyExistsException(String message) {
        super(message);
    }
}
