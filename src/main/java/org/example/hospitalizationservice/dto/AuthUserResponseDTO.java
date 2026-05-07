package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Response DTO from Auth Service after user creation")
public class AuthUserResponseDTO {
    @Schema(description = "User ID in Auth Service")
    private Long id;

    @Schema(description = "Username")
    private String username;

    @Schema(description = "Role (PATIENT/DOCTOR/ADMIN)")
    private String role;

    @Schema(description = "Associated patient ID (for PATIENT role)")
    private Long patientId;

    @Schema(description = "Associated doctor ID (for DOCTOR role)")
    private Long doctorId;
}