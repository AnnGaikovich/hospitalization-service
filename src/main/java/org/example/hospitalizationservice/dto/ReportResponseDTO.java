package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
@Schema(description = "Ward occupancy report")
public class ReportResponseDTO {

    @Schema(description = "Total number of wards")
    private Long totalWards;

    @Schema(description = "Total number of beds across all wards")
    private Long totalBeds;

    @Schema(description = "Number of occupied beds")
    private Long occupiedBeds;

    @Schema(description = "Number of free beds")
    private Long freeBeds;

    @Schema(description = "Overall occupancy percentage")
    private Double occupancyPercentage;

    @Schema(description = "Per‑ward occupancy details")
    private List<WardOccupancyDTO> wardOccupancies;
}