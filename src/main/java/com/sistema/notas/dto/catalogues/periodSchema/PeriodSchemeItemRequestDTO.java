package com.sistema.notas.dto.catalogues.periodSchema;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PeriodSchemeItemRequestDTO(
        @NotBlank(message = "El nombre del item no puede venir vacio")
        @Size(max = 50, message = "El nombre del item no puede tener más de 50 caracteres")
        String name,

        @NotNull(message = "El peso del item no puede venir vacio")
        @Positive(message = "El peso del item debe ser un número positivo válido.")
        @DecimalMax(value = "100.0", message = "El peso del item no puede ser mayor a 100.")
        Double weight,

        @NotNull(message = "El orden del item no puede venir vacio")
        @Positive(message = "El orden del item debe ser un número positivo válido.")
        Integer sortOrder,

        @NotNull(message = "El esquema de periodos es obligatorio.")
        @Positive(message = "El ID del esquema debe ser un número positivo válido.")
        Integer periodSchemeId
) {
    public PeriodSchemeItemRequestDTO {
        if (name != null) name = name.trim();
    }
}
