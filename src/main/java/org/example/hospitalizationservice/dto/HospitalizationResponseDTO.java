package org.example.hospitalizationservice.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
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