package org.example.hospitalizationservice.service;

import org.example.hospitalizationservice.dto.WardCreateRequestDTO;
import org.example.hospitalizationservice.dto.WardResponseDTO;
import org.example.hospitalizationservice.dto.WardUpdateRequestDTO;
import org.example.hospitalizationservice.entity.Department;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.enums.GenderType;
import org.example.hospitalizationservice.exception.DepartmentNotFoundException;
import org.example.hospitalizationservice.exception.WardHasActivePatientsException;
import org.example.hospitalizationservice.exception.WardNotFoundException;
import org.example.hospitalizationservice.repository.DepartmentRepository;
import org.example.hospitalizationservice.repository.HospitalizationRepository;
import org.example.hospitalizationservice.repository.WardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WardServiceTest {

    @Mock
    private WardRepository wardRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private HospitalizationRepository hospitalizationRepository;  // добавляем мок

    @InjectMocks
    private WardService wardService;

    private Ward ward;
    private Department department;

    @BeforeEach
    void setUp() {
        department = Department.builder().id(1L).name("Cardiology").build();
        ward = Ward.builder()
                .id(1L)
                .wardNumber("101")
                .departmentId(1L)
                .capacity(4)
                .currentOccupancy(2)
                .genderType(GenderType.M)
                .build();
    }

    @Test
    void createWard_shouldSaveAndReturnDto() {
        WardCreateRequestDTO request = new WardCreateRequestDTO();
        request.setWardNumber("101");
        request.setDepartmentId(1L);
        request.setCapacity(4);
        request.setGenderType("M");

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(wardRepository.save(any(Ward.class))).thenReturn(ward);

        WardResponseDTO response = wardService.createWard(request);

        assertNotNull(response);
        assertEquals("101", response.getWardNumber());
        verify(wardRepository, times(1)).save(any(Ward.class));
    }

    @Test
    void createWard_shouldThrowWhenDepartmentNotFound() {
        WardCreateRequestDTO request = new WardCreateRequestDTO();
        request.setDepartmentId(999L);

        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(DepartmentNotFoundException.class, () -> wardService.createWard(request));
    }

    @Test
    void deleteWard_shouldDeleteWhenExistsAndNoActivePatients() {
        when(wardRepository.existsById(1L)).thenReturn(true);
        when(hospitalizationRepository.existsByWardIdAndDischargeDateIsNull(1L)).thenReturn(false);
        doNothing().when(wardRepository).deleteById(1L);

        assertDoesNotThrow(() -> wardService.deleteWard(1L));
        verify(wardRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteWard_shouldThrowWhenHasActivePatients() {
        when(wardRepository.existsById(1L)).thenReturn(true);
        when(hospitalizationRepository.existsByWardIdAndDischargeDateIsNull(1L)).thenReturn(true);

        assertThrows(WardHasActivePatientsException.class, () -> wardService.deleteWard(1L));
        verify(wardRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteWard_shouldThrowWhenNotFound() {
        when(wardRepository.existsById(999L)).thenReturn(false);

        assertThrows(WardNotFoundException.class, () -> wardService.deleteWard(999L));
    }
}