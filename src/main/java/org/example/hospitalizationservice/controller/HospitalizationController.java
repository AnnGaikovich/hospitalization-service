package org.example.hospitalizationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.DischargeRequestDTO;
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
@Tag(name = "Hospitalizations", description = "Admissions, transfers, discharges and hospitalization history")
@SecurityRequirement(name = "bearerAuth")
public class HospitalizationController {

    private final HospitalizationService hospitalizationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Admit a patient", description = "Creates a new hospitalization record. Optimally assigns a ward automatically (by gender).")
    @ApiResponse(responseCode = "201", description = "Patient admitted", content = @Content(schema = @Schema(implementation = HospitalizationResponseDTO.class)))
    public ResponseEntity<HospitalizationResponseDTO> createHospitalization(@Valid @RequestBody HospitalizationCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hospitalizationService.createHospitalization(request));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR') or @hospitalizationService.isOwner(#patientId, authentication.name)")
    @Operation(summary = "Get hospitalization history for a patient", description = "Returns all past and current hospitalizations of a given patient.")
    public ResponseEntity<List<HospitalizationResponseDTO>> getHospitalizationsByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(hospitalizationService.getHospitalizationsByPatient(patientId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Get hospitalization by ID", description = "Retrieves one hospitalization record.")
    public ResponseEntity<HospitalizationResponseDTO> getHospitalization(@PathVariable Long id) {
        return ResponseEntity.ok(hospitalizationService.getHospitalization(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<HospitalizationResponseDTO>> getAllHospitalizations() {
        return ResponseEntity.ok(hospitalizationService.getAllHospitalizations());
    }

    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Transfer patient to another ward", description = "Moves the patient to a different ward. Updates occupancy counts automatically. ADMIN only.")
    public ResponseEntity<HospitalizationResponseDTO> transferPatient(@PathVariable Long id, @Valid @RequestBody HospitalizationTransferRequestDTO request) {
        return ResponseEntity.ok(hospitalizationService.transferPatient(id, request.getNewWardId()));
    }

    @PutMapping("/{id}/discharge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Discharge a patient", description = "Sets discharge date and frees a bed in the ward.")
    public ResponseEntity<HospitalizationResponseDTO> dischargePatient(
            @PathVariable Long id,
            @Valid @RequestBody DischargeRequestDTO request) {
        return ResponseEntity.ok(hospitalizationService.dischargePatient(id, request));
    }
}