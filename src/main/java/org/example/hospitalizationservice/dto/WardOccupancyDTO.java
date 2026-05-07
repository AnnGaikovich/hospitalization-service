package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Occupancy information for a single ward")
public class WardOccupancyDTO {

    private Long id;
    private String wardNumber;
    private String departmentName;
    private Integer capacity;
    private Integer currentOccupancy;

    @Schema(description = "Occupancy percentage (0.0 – 100.0)")
    private Double occupancyPercentage;
}