package org.example.hospitalizationservice.exception;

public class HospitalizationNotFoundException extends RuntimeException {
    public HospitalizationNotFoundException(String message) {
        super(message);
    }
}