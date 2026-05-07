package org.example.hospitalizationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
@Schema(description = "Запрос на выписку пациента")
public class DischargeRequestDTO {
    @NotNull
    @Schema(example = "2026-05-10", description = "Дата выписки")
    private LocalDate dischargeDate;
}