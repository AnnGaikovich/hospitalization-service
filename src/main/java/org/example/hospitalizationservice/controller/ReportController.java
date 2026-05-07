package org.example.hospitalizationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.hospitalizationservice.dto.ReportResponseDTO;
import org.example.hospitalizationservice.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Analytics and occupancy reports (ADMIN only)")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/wards-occupancy")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get detailed ward occupancy report", description = "Returns total beds, occupied/free beds, occupancy percentage and per‑ward statistics.")
    @ApiResponse(responseCode = "200", description = "Report generated", content = @Content(schema = @Schema(implementation = ReportResponseDTO.class)))
    public ResponseEntity<ReportResponseDTO> getWardsOccupancyReport() {
        return ResponseEntity.ok(reportService.getWardsOccupancyReport());
    }
}