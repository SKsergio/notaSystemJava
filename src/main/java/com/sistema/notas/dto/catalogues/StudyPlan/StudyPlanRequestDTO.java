package com.sistema.notas.dto.catalogues.StudyPlan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StudyPlanRequestDTO(
        @NotBlank(message = "El nombre del plan es obligatorio")
        @Size(max = 150, message = "El nombre del plan no puede tener mas de 150 caracteres")
        String name,

        @NotBlank(message = "La versión del plan es obligatoria")
        @Size(max = 30, message = "La versión no puede tener mas de 30 caracteres")
        String version,

        @NotNull(message = "La fecha de inicio de vigencia es obligatoria")
        LocalDate effectiveFrom,

        LocalDate effectiveTo,

        @NotNull(message = "El nivel educativo es obligatorio.")
        @Positive(message = "El ID del nivel educativo debe ser un número positivo válido.")
        Integer educationLevelId,

        @Positive(message = "El ID del esquema debe ser un número positivo válido.")
        Integer periodSchemeId
) {
    public StudyPlanRequestDTO {
        if (name != null) name = name.trim().toUpperCase();
        if (version != null) version = version.trim().toUpperCase();
    }
}
