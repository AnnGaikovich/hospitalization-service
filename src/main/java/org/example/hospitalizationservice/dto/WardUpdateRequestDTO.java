package org.example.hospitalizationservice.dto;

import lombok.Data;
import org.example.hospitalizationservice.enums.GenderType;

@Data
public class WardUpdateRequestDTO {
    private String wardNumber;
    private Long departmentId;
    private Integer capacity;
    private GenderType genderType;
}