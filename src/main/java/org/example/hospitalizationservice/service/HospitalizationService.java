package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hospitalizationservice.client.AuthServiceClient;
import org.example.hospitalizationservice.client.PatientServiceClient;
import org.example.hospitalizationservice.dto.*;
import org.example.hospitalizationservice.entity.Hospitalization;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.enums.GenderType;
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
    private final WardOptimizationService optimizationService;
    private final AuthServiceClient authServiceClient;

    @Transactional
    public HospitalizationResponseDTO createHospitalization(HospitalizationCreateRequestDTO request) {

        if (hospitalizationRepository.existsByPatientIdAndDischargeDateIsNull(request.getPatientId())) {
            throw new ActiveHospitalizationException("Patient already has an active hospitalization. Please discharge first.");
        }

        PatientInfoDTO patientInfo = patientServiceClient.getPatientInfo(request.getPatientId());
        if (patientInfo == null) {
            throw new RuntimeException("Patient not found");
        }

        Ward optimalWard = optimizationService.findOptimalWard(patientInfo.getGender(), request.getDoctorId());

         Hospitalization hospitalization = Hospitalization.builder()
                .patientId(request.getPatientId())
                .wardId(optimalWard.getId())
                .doctorId(request.getDoctorId())
                .admissionDate(LocalDate.now())
                .build();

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

        PatientInfoDTO patientInfo = patientServiceClient.getPatientInfo(hospitalization.getPatientId());
        if (patientInfo == null) {
            throw new RuntimeException("Patient not found");
        }
        GenderType patientGender = patientInfo.getGender();
        if (newWard.getGenderType() != patientGender) {
            throw new GenderMismatchException("Палата предназначена для пациентов пола '" + newWard.getGenderType() + "', а пациент имеет пол '" + patientGender + "'. Перевод невозможен.");
        }

        if (newWard.getCurrentOccupancy() >= newWard.getCapacity()) {
            throw new WardFullException("New ward is full");
        }

        oldWard.setCurrentOccupancy(oldWard.getCurrentOccupancy() - 1);
        wardRepository.save(oldWard);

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

        Ward ward = wardRepository.findById(hospitalization.getWardId())
                .orElseThrow(() -> new WardNotFoundException("Ward not found"));
        ward.setCurrentOccupancy(ward.getCurrentOccupancy() - 1);
        wardRepository.save(ward);

        Hospitalization updated = hospitalizationRepository.save(hospitalization);
        return toResponse(updated, ward);
    }

    @Transactional
    public HospitalizationResponseDTO dischargePatient(Long hospitalizationId, DischargeRequestDTO request) {
        Hospitalization hospitalization = hospitalizationRepository.findById(hospitalizationId)
                .orElseThrow(() -> new HospitalizationNotFoundException("Hospitalization not found"));
        if (hospitalization.getDischargeDate() != null) {
            throw new RuntimeException("Patient already discharged");
        }
        LocalDate dischargeDate = request.getDischargeDate();
        if (dischargeDate.isBefore(hospitalization.getAdmissionDate())) {
            throw new RuntimeException("Discharge date cannot be before admission date");
        }
        hospitalization.setDischargeDate(dischargeDate);

        Ward ward = wardRepository.findById(hospitalization.getWardId())
                .orElseThrow(() -> new WardNotFoundException("Ward not found"));
        ward.setCurrentOccupancy(ward.getCurrentOccupancy() - 1);
        wardRepository.save(ward);

        Hospitalization updated = hospitalizationRepository.save(hospitalization);
        return toResponse(updated, ward);
    }

    public boolean isOwner(Long patientId, String username) {
        try {
            Long authPatientId = authServiceClient.getPatientIdByUsername(username);
            return patientId.equals(authPatientId);
        } catch (Exception e) {
            return false;
        }
    }

    public List<HospitalizationResponseDTO> getAllHospitalizations() {
        return hospitalizationRepository.findAll().stream()
                .map(h -> {
                    Ward ward = wardRepository.findById(h.getWardId())
                            .orElseThrow(() -> new WardNotFoundException("Ward not found for hospitalization id: " + h.getId()));
                    return toResponse(h, ward);
                })
                .collect(Collectors.toList());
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