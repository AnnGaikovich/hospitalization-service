package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.*;
import org.example.hospitalizationservice.entity.Department;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.enums.GenderType;
import org.example.hospitalizationservice.exception.DepartmentNotFoundException;
import org.example.hospitalizationservice.exception.WardHasActivePatientsException;
import org.example.hospitalizationservice.exception.WardNotFoundException;
import org.example.hospitalizationservice.repository.DepartmentRepository;
import org.example.hospitalizationservice.repository.HospitalizationRepository;
import org.example.hospitalizationservice.repository.WardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WardService {
    private final WardRepository wardRepository;
    private final DepartmentRepository departmentRepository;
    private final HospitalizationRepository hospitalizationRepository;

    @Transactional
    public WardResponseDTO createWard(WardCreateRequestDTO request) {
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + request.getDepartmentId()));
        Ward ward = Ward.builder()
                .wardNumber(request.getWardNumber())
                .departmentId(department.getId())
                .capacity(request.getCapacity())
                .currentOccupancy(0)
                .genderType(GenderType.valueOf(request.getGenderType()))
                .build();
        Ward saved = wardRepository.save(ward);
        return toResponse(saved, department.getName());
    }


    public List<WardResponseDTO> getAllWards() {
        return wardRepository.findAll().stream()
                .map(ward -> {
                    Department department = departmentRepository.findById(ward.getDepartmentId())
                            .orElseThrow(() -> new DepartmentNotFoundException("Department not found"));
                    return toResponse(ward, department.getName());
                })
                .collect(Collectors.toList());
    }

    public WardResponseDTO getWard(Long id) {
        Ward ward = wardRepository.findById(id)
                .orElseThrow(() -> new WardNotFoundException("Ward not found with id: " + id));
        Department department = departmentRepository.findById(ward.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found"));
        return toResponse(ward, department.getName());
    }

    @Transactional
    public WardResponseDTO updateWard(Long id, WardUpdateRequestDTO request) {
        Ward ward = wardRepository.findById(id)
                .orElseThrow(() -> new WardNotFoundException("Ward not found with id: " + id));
        if (request.getWardNumber() != null) ward.setWardNumber(request.getWardNumber());
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new DepartmentNotFoundException("Department not found"));
            ward.setDepartmentId(department.getId());
        }
        if (request.getCapacity() != null) ward.setCapacity(request.getCapacity());
        if (request.getGenderType() != null) {
            ward.setGenderType(request.getGenderType()); // напрямую присваиваем GenderType
        }
        Ward updated = wardRepository.save(ward);
        Department department = departmentRepository.findById(updated.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found"));
        return toResponse(updated, department.getName());
    }

    @Transactional
    public void deleteWard(Long id) {
        if (!wardRepository.existsById(id)) {
            throw new WardNotFoundException("Ward not found with id: " + id);
        }

        if (hospitalizationRepository.existsByWardIdAndDischargeDateIsNull(id)) {
            throw new WardHasActivePatientsException("Невозможно удалить палату: в ней есть невыписанные пациенты. Сначала выпишите их.");
        }
        wardRepository.deleteById(id);
    }

    public List<WardOccupancyDTO> getOccupancy() {
        return wardRepository.findAll().stream()
                .map(ward -> {
                    Department department = departmentRepository.findById(ward.getDepartmentId())
                            .orElseThrow(() -> new DepartmentNotFoundException("Department not found"));
                    double percentage = ward.getCurrentOccupancy() * 100.0 / ward.getCapacity();
                    return WardOccupancyDTO.builder()
                            .id(ward.getId())
                            .wardNumber(ward.getWardNumber())
                            .departmentName(department.getName())
                            .capacity(ward.getCapacity())
                            .currentOccupancy(ward.getCurrentOccupancy())
                            .occupancyPercentage(Math.round(percentage * 100.0) / 100.0)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private WardResponseDTO toResponse(Ward ward, String departmentName) {
        return WardResponseDTO.builder()
                .id(ward.getId())
                .wardNumber(ward.getWardNumber())
                .departmentId(ward.getDepartmentId())
                .departmentName(departmentName)
                .capacity(ward.getCapacity())
                .currentOccupancy(ward.getCurrentOccupancy())
                .genderType(ward.getGenderType().name()) // enum -> строка
                .createdAt(ward.getCreatedAt())
                .updatedAt(ward.getUpdatedAt())
                .build();
    }
}