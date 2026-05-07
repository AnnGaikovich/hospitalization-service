package org.example.hospitalizationservice.exception;

public class DepartmentHasWardsException extends RuntimeException {
    public DepartmentHasWardsException(String message) {
        super(message);
    }
}