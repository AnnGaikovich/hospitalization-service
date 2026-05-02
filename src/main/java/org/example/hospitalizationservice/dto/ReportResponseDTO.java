package org.example.hospitalizationservice.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ReportResponseDTO {
    private Long totalWards;
    private Long totalBeds;
    private Long occupiedBeds;
    private Long freeBeds;
    private List<WardOccupancyDTO> wardOccupancies;

    @Data
    @Builder
    public static class WardOccupancyDTO {
        private Long wardId;
        private String wardNumber;
        private Integer capacity;
        private Integer currentOccupancy;
        private Double occupancyRate; // процент заполнения
    }
}