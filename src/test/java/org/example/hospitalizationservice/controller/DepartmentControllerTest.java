package org.example.hospitalizationservice.controller;

import org.example.hospitalizationservice.dto.DepartmentCreateRequestDTO;
import org.example.hospitalizationservice.dto.DepartmentResponseDTO;
import org.example.hospitalizationservice.dto.DepartmentUpdateRequestDTO;
import org.example.hospitalizationservice.service.DepartmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentControllerTest {

    @Mock
    private DepartmentService departmentService;

    @InjectMocks
    private DepartmentController departmentController;

    private DepartmentCreateRequestDTO createRequest;
    private DepartmentResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        createRequest = new DepartmentCreateRequestDTO();
        createRequest.setName("Cardiology");
        createRequest.setFloor(3);

        responseDTO = DepartmentResponseDTO.builder()
                .id(1L)
                .name("Cardiology")
                .floor(3)
                .build();
    }

    @Test
    void createDepartment_shouldReturnCreated() {
        when(departmentService.createDepartment(any(DepartmentCreateRequestDTO.class))).thenReturn(responseDTO);
        ResponseEntity<DepartmentResponseDTO> response = departmentController.createDepartment(createRequest);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void getAllDepartments_shouldReturnOk() {
        when(departmentService.getAllDepartments()).thenReturn(List.of(responseDTO));
        ResponseEntity<List<DepartmentResponseDTO>> response = departmentController.getAllDepartments();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getDepartment_shouldReturnOk() {
        when(departmentService.getDepartment(1L)).thenReturn(responseDTO);
        ResponseEntity<DepartmentResponseDTO> response = departmentController.getDepartment(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void updateDepartment_shouldReturnOk() {
        DepartmentUpdateRequestDTO updateRequest = new DepartmentUpdateRequestDTO();
        updateRequest.setName("Neurology");
        when(departmentService.updateDepartment(eq(1L), any(DepartmentUpdateRequestDTO.class))).thenReturn(responseDTO);
        ResponseEntity<DepartmentResponseDTO> response = departmentController.updateDepartment(1L, updateRequest);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void deleteDepartment_shouldReturnNoContent() {
        doNothing().when(departmentService).deleteDepartment(1L);
        ResponseEntity<Void> response = departmentController.deleteDepartment(1L);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(departmentService).deleteDepartment(1L);
    }
}