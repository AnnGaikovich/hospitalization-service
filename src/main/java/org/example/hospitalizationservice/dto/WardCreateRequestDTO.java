package org.example.hospitalizationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WardCreateRequestDTO {
    @NotBlank
    private String wardNumber;
    @NotNull
    private Long departmentId;
    @NotNull
    private Integer capacity;
    @NotBlank
    private String genderType; // "M" or "F"
}