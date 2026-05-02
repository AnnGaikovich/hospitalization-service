package org.example.hospitalizationservice.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WardResponseDTO {
    private Long id;
    private String wardNumber;
    private Long departmentId;
    private String departmentName;
    private Integer capacity;
    private Integer currentOccupancy;
    private String genderType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}