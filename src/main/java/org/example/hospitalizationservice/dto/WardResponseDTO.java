package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Response DTO for ward information")
public class WardResponseDTO {

    private Long id;
    private String wardNumber;
    private Long departmentId;
    private String departmentName;
    private Integer capacity;
    private Integer currentOccupancy;
    private String genderType; // "M" or "F"
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}