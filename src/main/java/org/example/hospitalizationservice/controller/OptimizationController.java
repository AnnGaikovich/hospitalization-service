package org.example.hospitalizationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.service.OptimizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/optimization")
@RequiredArgsConstructor
@Tag(name = "Optimization", description = "Оптимизация нагрузки на палаты")
public class OptimizationController {

    private final OptimizationService optimizationService;

    @PostMapping("/wards")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Запустить оптимизацию нагрузки на палаты (только ADMIN)")
    public ResponseEntity<Void> optimizeWards() {
        optimizationService.optimizeWards();
        return ResponseEntity.accepted().build();
    }
}