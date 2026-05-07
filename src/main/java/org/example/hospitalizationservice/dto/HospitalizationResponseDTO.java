package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Response DTO for a hospitalization record")
public class HospitalizationResponseDTO {

    private Long id;
    private Long patientId;
    private Long wardId;
    private Long doctorId;
    private LocalDate admissionDate;
    private LocalDate dischargeDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}