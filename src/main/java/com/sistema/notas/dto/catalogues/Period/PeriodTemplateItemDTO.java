package com.sistema.notas.dto.catalogues.Period;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Un periodo de la plantilla que se replica en cada curso del ciclo
public record PeriodTemplateItemDTO(
        @NotBlank(message = "El nombre del periodo no puede venir vacio")
        @Size(max = 50, message = "El nombre del periodo no puede tener más de 50 caracteres")
        String name,

        @NotNull(message = "La fecha de inicio no puede venir vacia")
        LocalDate startDate,

        @NotNull(message = "La fecha de fin no puede venir vacia")
        LocalDate endDate,

        @NotNull(message = "El peso del periodo no puede venir vacio")
        @Positive(message = "El peso del periodo debe ser un número positivo válido.")
        Double weight
) {
}
