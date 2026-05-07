package org.example.hospitalizationservice.exception;

import org.example.hospitalizationservice.dto.ErrorResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/test");
    }

    @Test
    void handleDepartmentNotFoundException_shouldReturn404() {
        DepartmentNotFoundException ex = new DepartmentNotFoundException("Department not found");
        ResponseEntity<ErrorResponseDTO> response = handler.handleNotFound(ex, request);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Department not found", response.getBody().getMessage());
    }

    @Test
    void handleWardFullException_shouldReturn400() {
        WardFullException ex = new WardFullException("Ward is full");
        ResponseEntity<ErrorResponseDTO> response = handler.handleWardFull(ex, request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Ward is full", response.getBody().getMessage());
    }

    @Test
    void handleGenderMismatchException_shouldReturn400() {
        GenderMismatchException ex = new GenderMismatchException("Gender mismatch");
        ResponseEntity<ErrorResponseDTO> response = handler.handleGenderMismatch(ex, request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Gender mismatch", response.getBody().getMessage());
    }

    @Test
    void handleDepartmentHasWardsException_shouldReturn409() {
        DepartmentHasWardsException ex = new DepartmentHasWardsException("Department has wards");
        ResponseEntity<ErrorResponseDTO> response = handler.handleDepartmentHasWards(ex, request);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Department has wards", response.getBody().getMessage());
    }

    @Test
    void handleWardHasActivePatientsException_shouldReturn409() {
        WardHasActivePatientsException ex = new WardHasActivePatientsException("Ward has active patients");
        ResponseEntity<ErrorResponseDTO> response = handler.handleWardHasActivePatients(ex, request);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Ward has active patients", response.getBody().getMessage());
    }

    @Test
    void handleNoAvailableWardException_shouldReturn400() {
        NoAvailableWardException ex = new NoAvailableWardException("No available ward");
        ResponseEntity<ErrorResponseDTO> response = handler.handleNoAvailableWard(ex, request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("No available ward", response.getBody().getMessage());
    }

    @Test
    void handleGlobalException_shouldReturn500() {
        Exception ex = new RuntimeException("Something went wrong");
        ResponseEntity<ErrorResponseDTO> response = handler.handleGlobalException(ex, request);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Internal Server Error", response.getBody().getError());
    }
}