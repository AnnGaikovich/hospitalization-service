package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
@Schema(description = "Request DTO for admitting a patient (hospitalization)")
public class HospitalizationCreateRequestDTO {

    @NotNull
    @Schema(example = "1001", description = "Patient ID (from Patient Service)")
    private Long patientId;

    @NotNull
    @Schema(example = "2001", description = "Doctor ID (from Schedule Service)")
    private Long doctorId;

    @NotNull
    @Schema(example = "2026-05-03", description = "Date of admission (optional, defaults to current date)")
    private LocalDate admissionDate;
}