package org.example.hospitalizationservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DepartmentCreateRequestDTO {
    @NotBlank
    private String name;
    private Integer floor;
    private String phoneNumber;
}