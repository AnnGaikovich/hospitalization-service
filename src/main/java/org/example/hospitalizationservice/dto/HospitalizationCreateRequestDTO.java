package org.example.hospitalizationservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class HospitalizationCreateRequestDTO {
    @NotNull
    private Long patientId;
    @NotNull
    private Long doctorId; // лечащий врач (из Schedule Service)
    @NotNull
    private LocalDate admissionDate;
}