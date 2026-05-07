package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request DTO for creating a new department")
public class DepartmentCreateRequestDTO {

    @NotBlank
    @Schema(example = "Cardiology", description = "Department name (unique)")
    private String name;

    @Schema(example = "3", description = "Floor number")
    private Integer floor;

    @Schema(example = "+375172345678", description = "Contact phone")
    private String phoneNumber;
}