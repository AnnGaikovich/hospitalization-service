package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Request DTO for creating a new ward")
public class WardCreateRequestDTO {

    @NotBlank
    @Schema(example = "201A", description = "Ward number (unique)")
    private String wardNumber;

    @NotNull
    @Schema(example = "1", description = "Department ID to which this ward belongs")
    private Long departmentId;

    @NotNull
    @Schema(example = "4", description = "Number of beds")
    private Integer capacity;

    @NotBlank
    @Schema(example = "M", allowableValues = {"M", "F"}, description = "Gender restriction (M = male, F = female)")
    private String genderType;
}