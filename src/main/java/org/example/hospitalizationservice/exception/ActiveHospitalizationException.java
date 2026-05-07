package org.example.hospitalizationservice.exception;

public class ActiveHospitalizationException extends RuntimeException {
    public ActiveHospitalizationException(String message) {
        super(message);
    }
}