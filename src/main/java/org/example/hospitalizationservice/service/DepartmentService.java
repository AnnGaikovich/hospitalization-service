package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.DepartmentCreateRequestDTO;
import org.example.hospitalizationservice.dto.DepartmentResponseDTO;
import org.example.hospitalizationservice.dto.DepartmentUpdateRequestDTO;
import org.example.hospitalizationservice.entity.Department;
import org.example.hospitalizationservice.exception.DepartmentAlreadyExistsException;
import org.example.hospitalizationservice.exception.DepartmentHasWardsException;
import org.example.hospitalizationservice.exception.DepartmentNotFoundException;
import org.example.hospitalizationservice.repository.DepartmentRepository;
import org.example.hospitalizationservice.repository.WardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final WardRepository wardRepository;

    @Transactional
    public DepartmentResponseDTO createDepartment(DepartmentCreateRequestDTO request) {
        // Проверка на дубликат имени
        if (departmentRepository.existsByName(request.getName())) {
            throw new DepartmentAlreadyExistsException("Department with name '" + request.getName() + "' already exists");
        }
        Department department = Department.builder()
                .name(request.getName())
                .floor(request.getFloor())
                .phoneNumber(request.getPhoneNumber())
                .build();
        Department saved = departmentRepository.save(department);
        return toResponse(saved);
    }

    public List<DepartmentResponseDTO> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public DepartmentResponseDTO getDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + id));
        return toResponse(department);
    }

    @Transactional
    public DepartmentResponseDTO updateDepartment(Long id, DepartmentUpdateRequestDTO request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + id));
        if (request.getName() != null && !request.getName().equals(department.getName())) {
            if (departmentRepository.existsByName(request.getName())) {
                throw new DepartmentAlreadyExistsException("Department with name '" + request.getName() + "' already exists");
            }
            department.setName(request.getName());
        }
        if (request.getFloor() != null) department.setFloor(request.getFloor());
        if (request.getPhoneNumber() != null) department.setPhoneNumber(request.getPhoneNumber());
        return toResponse(departmentRepository.save(department));
    }

    @Transactional
    public void deleteDepartment(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new DepartmentNotFoundException("Department not found with id: " + id);
        }

        if (wardRepository.existsByDepartmentId(id)) {
            throw new DepartmentHasWardsException("Невозможно удалить отделение: в нём есть палаты. Сначала удалите все палаты.");
        }
        departmentRepository.deleteById(id);
    }

    private DepartmentResponseDTO toResponse(Department department) {
        return DepartmentResponseDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .floor(department.getFloor())
                .phoneNumber(department.getPhoneNumber())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }
}