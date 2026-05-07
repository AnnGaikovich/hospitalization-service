package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for updating a department (all fields optional)")
public class DepartmentUpdateRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Schema(example = "Cardiology Department", description = "New department name")
    private String name;

    @Min(value = 0, message = "Floor cannot be negative")
    @Schema(example = "4", description = "New floor number")
    private Integer floor;

    @Size(max = 20, message = "Phone number max 20 characters")
    @Schema(example = "+375172999999", description = "New phone number")
    private String phoneNumber;
}