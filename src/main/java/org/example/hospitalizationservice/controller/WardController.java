package org.example.hospitalizationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.*;
import org.example.hospitalizationservice.service.WardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/wards")
@RequiredArgsConstructor
@Tag(name = "Wards", description = "Manage hospital wards (beds, gender restrictions, occupancy)")
@SecurityRequirement(name = "bearerAuth")
public class WardController {

    private final WardService wardService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a ward", description = "Adds a new ward. ADMIN only.")
    @ApiResponse(responseCode = "201", description = "Ward created", content = @Content(schema = @Schema(implementation = WardResponseDTO.class)))
    public ResponseEntity<WardResponseDTO> createWard(@Valid @RequestBody WardCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wardService.createWard(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all wards", description = "Returns all wards. ADMIN only.")
    public ResponseEntity<List<WardResponseDTO>> getAllWards() {
        return ResponseEntity.ok(wardService.getAllWards());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
    @Operation(summary = "Get ward by ID", description = "ADMIN only.")
    public ResponseEntity<WardResponseDTO> getWard(@PathVariable Long id) {
        return ResponseEntity.ok(wardService.getWard(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update ward", description = "Updates ward details (capacity, gender type, etc.). ADMIN only.")
    public ResponseEntity<WardResponseDTO> updateWard(@PathVariable Long id, @Valid @RequestBody WardUpdateRequestDTO request) {
        return ResponseEntity.ok(wardService.updateWard(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete ward", description = "ADMIN only.")
    @ApiResponse(responseCode = "204", description = "Ward deleted")
    public ResponseEntity<Void> deleteWard(@PathVariable Long id) {
        wardService.deleteWard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/occupancy")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "View current ward occupancy", description = "Returns real-time occupancy for each ward with occupancy percentage.")
    public ResponseEntity<List<WardOccupancyDTO>> getOccupancy() {
        return ResponseEntity.ok(wardService.getOccupancy());
    }
}