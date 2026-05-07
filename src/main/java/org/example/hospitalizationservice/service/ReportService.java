package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.ReportResponseDTO;
import org.example.hospitalizationservice.dto.WardOccupancyDTO;
import org.example.hospitalizationservice.entity.Department;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.repository.DepartmentRepository;
import org.example.hospitalizationservice.repository.WardRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final WardRepository wardRepository;
    private final DepartmentRepository departmentRepository;

    public ReportResponseDTO getWardsOccupancyReport() {
        List<Ward> wards = wardRepository.findAll();
        long totalBeds = wards.stream().mapToLong(Ward::getCapacity).sum();
        long occupiedBeds = wards.stream().mapToLong(Ward::getCurrentOccupancy).sum();
        long freeBeds = totalBeds - occupiedBeds;
        double occupancyPercentage = totalBeds == 0 ? 0 : (occupiedBeds * 100.0 / totalBeds);

        List<WardOccupancyDTO> wardOccupancies = wards.stream().map(ward -> {
            String departmentName = departmentRepository.findById(ward.getDepartmentId())
                    .map(Department::getName)
                    .orElse("Unknown department");
            double load = (double) ward.getCurrentOccupancy() / ward.getCapacity();
            return WardOccupancyDTO.builder()
                    .id(ward.getId())
                    .wardNumber(ward.getWardNumber())
                    .departmentName(departmentName)
                    .capacity(ward.getCapacity())
                    .currentOccupancy(ward.getCurrentOccupancy())
                    .occupancyPercentage(Math.round(load * 10000) / 100.0)
                    .build();
        }).collect(Collectors.toList());

        return ReportResponseDTO.builder()
                .totalWards((long) wards.size())
                .totalBeds(totalBeds)
                .occupiedBeds(occupiedBeds)
                .freeBeds(freeBeds)
                .occupancyPercentage(Math.round(occupancyPercentage * 100) / 100.0)
                .wardOccupancies(wardOccupancies)
                .build();
    }
}