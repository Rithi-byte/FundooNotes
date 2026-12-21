package com.fundoonotes.exception;

// 404: the label does not exist or belongs to another user
public class LabelNotFoundException extends RuntimeException {
    public LabelNotFoundException(String message) {
        super(message);
    }
}
