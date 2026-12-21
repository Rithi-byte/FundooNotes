package com.fundoonotes.exception;

// 404: the note does not exist or belongs to another user
public class NoteNotFoundException extends RuntimeException {
    public NoteNotFoundException(String message) {
        super(message);
    }
}
