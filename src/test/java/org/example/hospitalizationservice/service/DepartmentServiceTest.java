package org.example.hospitalizationservice.service;

import org.example.hospitalizationservice.dto.DepartmentCreateRequestDTO;
import org.example.hospitalizationservice.dto.DepartmentResponseDTO;
import org.example.hospitalizationservice.dto.DepartmentUpdateRequestDTO;
import org.example.hospitalizationservice.entity.Department;
import org.example.hospitalizationservice.exception.DepartmentHasWardsException;
import org.example.hospitalizationservice.exception.DepartmentNotFoundException;
import org.example.hospitalizationservice.repository.DepartmentRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private WardRepository wardRepository;  // добавляем мок

    @InjectMocks
    private DepartmentService departmentService;

    private Department department;

    @BeforeEach
    void setUp() {
        department = Department.builder()
                .id(1L)
                .name("Cardiology")
                .floor(3)
                .phoneNumber("123456")
                .build();
    }

    @Test
    void createDepartment_shouldSaveAndReturnDto() {
        DepartmentCreateRequestDTO request = new DepartmentCreateRequestDTO();
        request.setName("Cardiology");
        request.setFloor(3);
        request.setPhoneNumber("123456");

        when(departmentRepository.save(any(Department.class))).thenReturn(department);

        DepartmentResponseDTO response = departmentService.createDepartment(request);

        assertNotNull(response);
        assertEquals(department.getId(), response.getId());
        verify(departmentRepository, times(1)).save(any(Department.class));
    }

    @Test
    void getDepartment_shouldReturnDtoWhenExists() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        DepartmentResponseDTO response = departmentService.getDepartment(1L);

        assertNotNull(response);
        assertEquals(department.getId(), response.getId());
    }

    @Test
    void getDepartment_shouldThrowWhenNotFound() {
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(DepartmentNotFoundException.class, () -> departmentService.getDepartment(999L));
    }

    @Test
    void updateDepartment_shouldUpdateAndReturnDto() {
        DepartmentUpdateRequestDTO request = new DepartmentUpdateRequestDTO();
        request.setName("Updated Cardiology");
        request.setFloor(4);

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any(Department.class))).thenReturn(department);

        DepartmentResponseDTO response = departmentService.updateDepartment(1L, request);

        assertNotNull(response);
        assertEquals("Updated Cardiology", department.getName());
    }

    @Test
    void deleteDepartment_shouldDeleteWhenExistsAndNoWards() {
        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(wardRepository.existsByDepartmentId(1L)).thenReturn(false);
        doNothing().when(departmentRepository).deleteById(1L);

        assertDoesNotThrow(() -> departmentService.deleteDepartment(1L));
        verify(departmentRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteDepartment_shouldThrowWhenHasWards() {
        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(wardRepository.existsByDepartmentId(1L)).thenReturn(true);

        assertThrows(DepartmentHasWardsException.class, () -> departmentService.deleteDepartment(1L));
        verify(departmentRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteDepartment_shouldThrowWhenNotFound() {
        when(departmentRepository.existsById(999L)).thenReturn(false);

        assertThrows(DepartmentNotFoundException.class, () -> departmentService.deleteDepartment(999L));
        verify(wardRepository, never()).existsByDepartmentId(anyLong());
    }
}