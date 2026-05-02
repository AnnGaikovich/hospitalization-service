package org.example.hospitalizationservice.exception;

public class GenderMismatchException extends RuntimeException {
    public GenderMismatchException(String message) {
        super(message);
    }
}