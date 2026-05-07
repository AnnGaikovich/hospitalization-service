package org.example.hospitalizationservice.controller;

import org.example.hospitalizationservice.dto.DischargeRequestDTO;
import org.example.hospitalizationservice.dto.HospitalizationCreateRequestDTO;
import org.example.hospitalizationservice.dto.HospitalizationResponseDTO;
import org.example.hospitalizationservice.dto.HospitalizationTransferRequestDTO;
import org.example.hospitalizationservice.service.HospitalizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HospitalizationControllerTest {

    @Mock
    private HospitalizationService hospitalizationService;

    @InjectMocks
    private HospitalizationController hospitalizationController;

    private HospitalizationCreateRequestDTO createRequest;
    private HospitalizationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        createRequest = new HospitalizationCreateRequestDTO();
        createRequest.setPatientId(1L);
        createRequest.setDoctorId(1L);
        createRequest.setAdmissionDate(LocalDate.now());

        responseDTO = HospitalizationResponseDTO.builder()
                .id(1L)
                .patientId(1L)
                .doctorId(1L)
                .admissionDate(LocalDate.now())
                .build();
    }

    @Test
    void createHospitalization_shouldReturnCreated() {
        when(hospitalizationService.createHospitalization(any(HospitalizationCreateRequestDTO.class))).thenReturn(responseDTO);
        ResponseEntity<HospitalizationResponseDTO> response = hospitalizationController.createHospitalization(createRequest);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void getHospitalizationsByPatient_shouldReturnOk() {
        when(hospitalizationService.getHospitalizationsByPatient(1L)).thenReturn(List.of(responseDTO));
        ResponseEntity<List<HospitalizationResponseDTO>> response = hospitalizationController.getHospitalizationsByPatient(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getHospitalization_shouldReturnOk() {
        when(hospitalizationService.getHospitalization(1L)).thenReturn(responseDTO);
        ResponseEntity<HospitalizationResponseDTO> response = hospitalizationController.getHospitalization(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void transferPatient_shouldReturnOk() {
        HospitalizationTransferRequestDTO transferRequest = new HospitalizationTransferRequestDTO();
        transferRequest.setNewWardId(2L);
        when(hospitalizationService.transferPatient(eq(1L), eq(2L))).thenReturn(responseDTO);
        ResponseEntity<HospitalizationResponseDTO> response = hospitalizationController.transferPatient(1L, transferRequest);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void dischargePatient_shouldReturnOk() {
        DischargeRequestDTO request = new DischargeRequestDTO();
        request.setDischargeDate(LocalDate.now());
        when(hospitalizationService.dischargePatient(eq(1L), any(DischargeRequestDTO.class))).thenReturn(responseDTO);
        ResponseEntity<HospitalizationResponseDTO> response = hospitalizationController.dischargePatient(1L, request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}