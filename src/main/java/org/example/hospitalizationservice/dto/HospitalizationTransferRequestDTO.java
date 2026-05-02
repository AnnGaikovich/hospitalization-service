package org.example.hospitalizationservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HospitalizationTransferRequestDTO {
    @NotNull
    private Long newWardId;
}