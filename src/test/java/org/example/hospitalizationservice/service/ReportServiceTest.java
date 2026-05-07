package org.example.hospitalizationservice.service;

import org.example.hospitalizationservice.dto.ReportResponseDTO;
import org.example.hospitalizationservice.entity.Department;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.enums.GenderType;
import org.example.hospitalizationservice.repository.DepartmentRepository;
import org.example.hospitalizationservice.repository.WardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private WardRepository wardRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    void getWardsOccupancyReport_shouldReturnReport() {
        Department department = Department.builder().id(1L).name("Cardiology").build();
        Ward ward = Ward.builder()
                .id(1L)
                .wardNumber("101")
                .departmentId(1L)
                .capacity(4)
                .currentOccupancy(2)
                .genderType(GenderType.M)
                .build();
        when(wardRepository.findAll()).thenReturn(List.of(ward));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        ReportResponseDTO report = reportService.getWardsOccupancyReport();
        assertNotNull(report);
        assertEquals(1L, report.getTotalWards());
        assertEquals(4L, report.getTotalBeds());
        assertEquals(2L, report.getOccupiedBeds());
        assertEquals(2L, report.getFreeBeds());
        assertEquals(50.0, report.getOccupancyPercentage());
    }
}