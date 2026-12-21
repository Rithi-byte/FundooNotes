package com.fundoonotes.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/*
Add global exception classes and handler.
*/
// Same error format for every failed request
@Getter
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private String message;
    private int statusCode;
    private LocalDateTime timestamp;
    // Only filled for validation errors
    private List<String> errors;

    public ErrorResponse(String message, int statusCode) {
        this(message, statusCode, LocalDateTime.now(), null);
    }
}
