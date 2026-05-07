package org.example.hospitalizationservice.exception;

public class NoAvailableWardException extends RuntimeException {
    public NoAvailableWardException(String message) {
        super(message);
    }
}