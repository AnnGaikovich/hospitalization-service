package org.example.hospitalizationservice.dto;

import lombok.Data;

@Data
public class DoctorInfoDTO {
    private Long id;
    private String lastName;
    private String firstName;
    private String middleName;
    private String specializationName;
    private Long departmentId;
}