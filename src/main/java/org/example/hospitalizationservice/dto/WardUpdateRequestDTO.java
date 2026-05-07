package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.example.hospitalizationservice.enums.GenderType;

@Data
@Schema(description = "Request DTO for updating a ward (all fields optional)")
public class WardUpdateRequestDTO {

    @Schema(example = "201B", description = "New ward number")
    private String wardNumber;

    @Schema(example = "2", description = "New department ID")
    private Long departmentId;

    @Schema(example = "6", description = "New capacity")
    private Integer capacity;

    @Schema(example = "F", allowableValues = {"M", "F"}, description = "New gender restriction")
    private GenderType genderType;
}