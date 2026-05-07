package org.example.hospitalizationservice.controller;

import org.example.hospitalizationservice.dto.*;
import org.example.hospitalizationservice.service.WardService;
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
class WardControllerTest {

    @Mock
    private WardService wardService;

    @InjectMocks
    private WardController wardController;

    private WardCreateRequestDTO createRequest;
    private WardResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        createRequest = new WardCreateRequestDTO();
        createRequest.setWardNumber("101");
        createRequest.setDepartmentId(1L);
        createRequest.setCapacity(4);
        createRequest.setGenderType("M");

        responseDTO = WardResponseDTO.builder()
                .id(1L)
                .wardNumber("101")
                .departmentId(1L)
                .capacity(4)
                .currentOccupancy(0)
                .genderType("M")
                .build();
    }

    @Test
    void createWard_shouldReturnCreated() {
        when(wardService.createWard(any(WardCreateRequestDTO.class))).thenReturn(responseDTO);
        ResponseEntity<WardResponseDTO> response = wardController.createWard(createRequest);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void getAllWards_shouldReturnOk() {
        when(wardService.getAllWards()).thenReturn(List.of(responseDTO));
        ResponseEntity<List<WardResponseDTO>> response = wardController.getAllWards();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getWard_shouldReturnOk() {
        when(wardService.getWard(1L)).thenReturn(responseDTO);
        ResponseEntity<WardResponseDTO> response = wardController.getWard(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void updateWard_shouldReturnOk() {
        WardUpdateRequestDTO updateRequest = new WardUpdateRequestDTO();
        updateRequest.setCapacity(5);
        when(wardService.updateWard(eq(1L), any(WardUpdateRequestDTO.class))).thenReturn(responseDTO);
        ResponseEntity<WardResponseDTO> response = wardController.updateWard(1L, updateRequest);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void deleteWard_shouldReturnNoContent() {
        doNothing().when(wardService).deleteWard(1L);
        ResponseEntity<Void> response = wardController.deleteWard(1L);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void getOccupancy_shouldReturnOk() {
        List<WardOccupancyDTO> occupancy = List.of(WardOccupancyDTO.builder().id(1L).build());
        when(wardService.getOccupancy()).thenReturn(occupancy);
        ResponseEntity<List<WardOccupancyDTO>> response = wardController.getOccupancy();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }
}