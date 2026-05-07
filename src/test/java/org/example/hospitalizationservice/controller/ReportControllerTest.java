package org.example.hospitalizationservice.controller;

import org.example.hospitalizationservice.dto.ReportResponseDTO;
import org.example.hospitalizationservice.service.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    @InjectMocks
    private ReportController reportController;

    @Test
    void getWardsOccupancyReport_shouldReturnOk() {
        ReportResponseDTO report = ReportResponseDTO.builder().totalWards(5L).build();
        when(reportService.getWardsOccupancyReport()).thenReturn(report);
        ResponseEntity<ReportResponseDTO> response = reportController.getWardsOccupancyReport();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5L, response.getBody().getTotalWards());
    }
}