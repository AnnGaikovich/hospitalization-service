package org.example.hospitalizationservice.service;

import org.example.hospitalizationservice.client.PatientServiceClient;
import org.example.hospitalizationservice.dto.HospitalizationCreateRequestDTO;
import org.example.hospitalizationservice.dto.HospitalizationResponseDTO;
import org.example.hospitalizationservice.dto.PatientInfoDTO;
import org.example.hospitalizationservice.entity.Hospitalization;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.enums.GenderType;
import org.example.hospitalizationservice.exception.HospitalizationNotFoundException;
import org.example.hospitalizationservice.repository.HospitalizationRepository;
import org.example.hospitalizationservice.repository.WardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HospitalizationServiceTest {

    @Mock
    private HospitalizationRepository hospitalizationRepository;

    @Mock
    private WardRepository wardRepository;

    @Mock
    private PatientServiceClient patientServiceClient;

    @Mock
    private WardOptimizationService optimizationService;

    @InjectMocks
    private HospitalizationService hospitalizationService;

    private Ward ward;
    private PatientInfoDTO patientInfo;

    @BeforeEach
    void setUp() {
        ward = Ward.builder()
                .id(1L)
                .wardNumber("101")
                .capacity(4)
                .currentOccupancy(2)
                .genderType(GenderType.M)
                .build();

        patientInfo = new PatientInfoDTO();
        patientInfo.setId(100L);
        patientInfo.setGender(GenderType.M);
    }

    @Test
    void transferPatient_shouldUpdateWards() {
        Long hospitalizationId = 1L;
        Long newWardId = 2L;

        Hospitalization hospitalization = Hospitalization.builder()
                .id(hospitalizationId)
                .patientId(100L)
                .wardId(1L)
                .doctorId(200L)
                .admissionDate(LocalDate.now())
                .build();

        Ward newWard = Ward.builder()
                .id(newWardId)
                .capacity(4)
                .currentOccupancy(1)
                .genderType(GenderType.M)
                .build();

        when(hospitalizationRepository.findById(hospitalizationId)).thenReturn(Optional.of(hospitalization));
        when(wardRepository.findById(1L)).thenReturn(Optional.of(ward));
        when(wardRepository.findById(newWardId)).thenReturn(Optional.of(newWard));
        when(patientServiceClient.getPatientInfo(100L)).thenReturn(patientInfo);
        when(wardRepository.save(any(Ward.class))).thenReturn(ward);
        when(hospitalizationRepository.save(any(Hospitalization.class))).thenReturn(hospitalization);

        HospitalizationResponseDTO response = hospitalizationService.transferPatient(hospitalizationId, newWardId);

        assertNotNull(response);
        assertEquals(newWardId, response.getWardId());
        verify(hospitalizationRepository, times(1)).save(hospitalization);
        verify(wardRepository, times(2)).save(any(Ward.class)); // старую и новую палату
    }
}