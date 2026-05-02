package org.example.hospitalizationservice.exception;

public class WardFullException extends RuntimeException {
    public WardFullException(String message) {
        super(message);
    }
}