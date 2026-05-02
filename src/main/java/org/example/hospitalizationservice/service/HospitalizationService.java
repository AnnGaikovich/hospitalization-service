package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hospitalizationservice.client.PatientServiceClient;
import org.example.hospitalizationservice.dto.*;
import org.example.hospitalizationservice.entity.Hospitalization;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.exception.*;
import org.example.hospitalizationservice.repository.HospitalizationRepository;
import org.example.hospitalizationservice.repository.WardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HospitalizationService {
    private final HospitalizationRepository hospitalizationRepository;
    private final WardRepository wardRepository;
    private final PatientServiceClient patientServiceClient;
    private final OptimizationService optimizationService;

    @Transactional
    public HospitalizationResponseDTO createHospitalization(HospitalizationCreateRequestDTO request) {
        // 1. Получить данные пациента из Patient Service
        PatientInfoDTO patientInfo = patientServiceClient.getPatientInfo(request.getPatientId());
        if (patientInfo == null) {
            throw new RuntimeException("Patient not found in Patient Service");
        }

        // 2. Подобрать подходящую палату
        Ward optimalWard = optimizationService.findOptimalWard(
                patientInfo.getGender(),
                request.getDoctorId()
        );
        if (optimalWard == null) {
            throw new RuntimeException("No suitable ward available");
        }

        // 3. Создать госпитализацию
        Hospitalization hospitalization = Hospitalization.builder()
                .patientId(request.getPatientId())
                .wardId(optimalWard.getId())
                .doctorId(request.getDoctorId())
                .admissionDate(LocalDate.now())
                .build();

        // 4. Увеличить занятость палаты
        optimalWard.setCurrentOccupancy(optimalWard.getCurrentOccupancy() + 1);
        wardRepository.save(optimalWard);

        Hospitalization saved = hospitalizationRepository.save(hospitalization);
        return toResponse(saved, optimalWard);
    }

    public List<HospitalizationResponseDTO> getHospitalizationsByPatient(Long patientId) {
        return hospitalizationRepository.findByPatientId(patientId).stream()
                .map(h -> {
                    Ward ward = wardRepository.findById(h.getWardId())
                            .orElseThrow(() -> new WardNotFoundException("Ward not found"));
                    return toResponse(h, ward);
                })
                .collect(Collectors.toList());
    }

    public HospitalizationResponseDTO getHospitalization(Long id) {
        Hospitalization hospitalization = hospitalizationRepository.findById(id)
                .orElseThrow(() -> new HospitalizationNotFoundException("Hospitalization not found with id: " + id));
        Ward ward = wardRepository.findById(hospitalization.getWardId())
                .orElseThrow(() -> new WardNotFoundException("Ward not found"));
        return toResponse(hospitalization, ward);
    }

    @Transactional
    public HospitalizationResponseDTO transferPatient(Long hospitalizationId, Long newWardId) {
        Hospitalization hospitalization = hospitalizationRepository.findById(hospitalizationId)
                .orElseThrow(() -> new HospitalizationNotFoundException("Hospitalization not found"));
        Ward oldWard = wardRepository.findById(hospitalization.getWardId())
                .orElseThrow(() -> new WardNotFoundException("Old ward not found"));
        Ward newWard = wardRepository.findById(newWardId)
                .orElseThrow(() -> new WardNotFoundException("New ward not found"));

        if (newWard.getCurrentOccupancy() >= newWard.getCapacity()) {
            throw new WardFullException("New ward is full");
        }

        // Уменьшить занятость старой палаты
        oldWard.setCurrentOccupancy(oldWard.getCurrentOccupancy() - 1);
        wardRepository.save(oldWard);

        // Увеличить занятость новой палаты
        newWard.setCurrentOccupancy(newWard.getCurrentOccupancy() + 1);
        wardRepository.save(newWard);

        hospitalization.setWardId(newWardId);
        Hospitalization updated = hospitalizationRepository.save(hospitalization);
        return toResponse(updated, newWard);
    }

    @Transactional
    public HospitalizationResponseDTO dischargePatient(Long hospitalizationId) {
        Hospitalization hospitalization = hospitalizationRepository.findById(hospitalizationId)
                .orElseThrow(() -> new HospitalizationNotFoundException("Hospitalization not found"));
        if (hospitalization.getDischargeDate() != null) {
            throw new RuntimeException("Patient already discharged");
        }
        hospitalization.setDischargeDate(LocalDate.now());

        // Освободить место в палате
        Ward ward = wardRepository.findById(hospitalization.getWardId())
                .orElseThrow(() -> new WardNotFoundException("Ward not found"));
        ward.setCurrentOccupancy(ward.getCurrentOccupancy() - 1);
        wardRepository.save(ward);

        Hospitalization updated = hospitalizationRepository.save(hospitalization);
        return toResponse(updated, ward);
    }

    private HospitalizationResponseDTO toResponse(Hospitalization h, Ward ward) {
        return HospitalizationResponseDTO.builder()
                .id(h.getId())
                .patientId(h.getPatientId())
                .wardId(h.getWardId())
                .doctorId(h.getDoctorId())
                .admissionDate(h.getAdmissionDate())
                .dischargeDate(h.getDischargeDate())
                .createdAt(h.getCreatedAt())
                .updatedAt(h.getUpdatedAt())
                .build();
    }
}