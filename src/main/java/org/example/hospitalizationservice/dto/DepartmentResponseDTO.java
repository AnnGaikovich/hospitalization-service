package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Response DTO for department information")
public class DepartmentResponseDTO {

    private Long id;
    private String name;
    private Integer floor;
    private String phoneNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}