package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Request DTO for transferring a patient to another ward")
public class HospitalizationTransferRequestDTO {

    @NotNull
    @Schema(example = "5", description = "ID of the destination ward")
    private Long newWardId;
}