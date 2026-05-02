package org.example.hospitalizationservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DepartmentUpdateRequestDTO {

    @Size(min = 2, max = 100, message = "Название отделения должно быть от 2 до 100 символов")
    private String name;

    @Min(value = 0, message = "Этаж не может быть отрицательным")
    private Integer floor;

    @Size(max = 20, message = "Номер телефона не должен превышать 20 символов")
    private String phoneNumber;
}