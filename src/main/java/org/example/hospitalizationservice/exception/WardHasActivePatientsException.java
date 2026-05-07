package org.example.hospitalizationservice.exception;

public class WardHasActivePatientsException extends RuntimeException {
    public WardHasActivePatientsException(String message) {
        super(message);
    }
}