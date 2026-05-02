package org.example.hospitalizationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.HospitalizationCreateRequestDTO;
import org.example.hospitalizationservice.dto.HospitalizationResponseDTO;
import org.example.hospitalizationservice.dto.HospitalizationTransferRequestDTO;
import org.example.hospitalizationservice.service.HospitalizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitalizations")
@RequiredArgsConstructor
@Tag(name = "Hospitalizations", description = "Управление госпитализациями")
public class HospitalizationController {

    private final HospitalizationService hospitalizationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Оформить госпитализацию (ADMIN или DOCTOR)")
    public ResponseEntity<HospitalizationResponseDTO> createHospitalization(@Valid @RequestBody HospitalizationCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hospitalizationService.createHospitalization(request));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Получить историю госпитализаций пациента (ADMIN, DOCTOR)")
    public ResponseEntity<List<HospitalizationResponseDTO>> getHospitalizationsByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(hospitalizationService.getHospitalizationsByPatient(patientId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Получить госпитализацию по ID (ADMIN, DOCTOR)")
    public ResponseEntity<HospitalizationResponseDTO> getHospitalization(@PathVariable Long id) {
        return ResponseEntity.ok(hospitalizationService.getHospitalization(id));
    }

    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Перевести пациента в другую палату (только ADMIN)")
    public ResponseEntity<HospitalizationResponseDTO> transferPatient(@PathVariable Long id,
                                                                      @Valid @RequestBody HospitalizationTransferRequestDTO request) {
        return ResponseEntity.ok(hospitalizationService.transferPatient(id, request.getNewWardId()));
    }

    @PutMapping("/{id}/discharge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Выписать пациента (ADMIN или DOCTOR)")
    public ResponseEntity<HospitalizationResponseDTO> dischargePatient(@PathVariable Long id) {
        return ResponseEntity.ok(hospitalizationService.dischargePatient(id));
    }
}