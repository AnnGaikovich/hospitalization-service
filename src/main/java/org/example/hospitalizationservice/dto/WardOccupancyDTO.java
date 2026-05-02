package org.example.hospitalizationservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WardOccupancyDTO {
    private Long id;
    private String wardNumber;
    private String departmentName;
    private Integer capacity;
    private Integer currentOccupancy;
    private Double occupancyPercentage; // процент занятости
}