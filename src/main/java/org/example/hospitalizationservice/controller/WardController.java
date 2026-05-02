package org.example.hospitalizationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "Wards", description = "Управление палатами")
public class WardController {

    private final WardService wardService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать палату (только ADMIN)")
    public ResponseEntity<WardResponseDTO> createWard(@Valid @RequestBody WardCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wardService.createWard(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить все палаты (только ADMIN)")
    public ResponseEntity<List<WardResponseDTO>> getAllWards() {
        return ResponseEntity.ok(wardService.getAllWards());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить палату по ID (только ADMIN)")
    public ResponseEntity<WardResponseDTO> getWard(@PathVariable Long id) {
        return ResponseEntity.ok(wardService.getWard(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обновить палату (только ADMIN)")
    public ResponseEntity<WardResponseDTO> updateWard(@PathVariable Long id,
                                                      @Valid @RequestBody WardUpdateRequestDTO request) {
        return ResponseEntity.ok(wardService.updateWard(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить палату (только ADMIN)")
    public ResponseEntity<Void> deleteWard(@PathVariable Long id) {
        wardService.deleteWard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/occupancy")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @Operation(summary = "Просмотр текущей занятости палат (ADMIN, DOCTOR)")
    public ResponseEntity<List<WardOccupancyDTO>> getOccupancy() {
        return ResponseEntity.ok(wardService.getOccupancy());
    }
}