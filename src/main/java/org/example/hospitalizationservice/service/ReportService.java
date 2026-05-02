package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.ReportResponseDTO;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.repository.WardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final WardRepository wardRepository;

    public ReportResponseDTO getWardsOccupancyReport() {
        List<Ward> wards = wardRepository.findAll();
        long totalBeds = wards.stream().mapToLong(Ward::getCapacity).sum();
        long occupiedBeds = wards.stream().mapToLong(Ward::getCurrentOccupancy).sum();
        double occupancyRate = totalBeds == 0 ? 0 : (occupiedBeds * 100.0 / totalBeds);
        return ReportResponseDTO.builder()
                .totalWards((long) wards.size())
                .totalBeds(totalBeds)
                .occupiedBeds(occupiedBeds)
                .build();
    }
}