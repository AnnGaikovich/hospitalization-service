package org.example.hospitalizationservice.dto;

import lombok.Data;
import java.time.LocalDate;
import org.example.hospitalizationservice.enums.GenderType;

@Data
public class PatientInfoDTO {
    private Long id;
    private String lastName;
    private String firstName;
    private String middleName;
    private LocalDate birthDate;
    private GenderType gender; // "M" or "F"
    private String phone;
    private String email;
}