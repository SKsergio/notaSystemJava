package com.sistema.notas.dto.core.studyPlanSubject;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record StudyPlanSubjectRequestDTO(
        @PositiveOrZero(message = "Las unidades valorativas no pueden ser negativas.")
        Integer creditUnits,

        @PositiveOrZero(message = "Las horas semanales no pueden ser negativas.")
        Integer weeklyHours,

        @NotNull(message = "Debe indicar si la materia es obligatoria.")
        Boolean isMandatory,

        @NotNull(message = "El orden de la materia es obligatorio.")
        @Min(value = 1, message = "El orden debe ser al menos 1.")
        Integer sortOrder,

        @NotNull(message = "El plan de estudios es obligatorio.")
        @Positive(message = "El ID del plan de estudios debe ser un número positivo válido.")
        Integer studyPlanId,

        @NotNull(message = "El grado es obligatorio.")
        @Positive(message = "El ID del grado debe ser un número positivo válido.")
        Integer degreeId,

        @NotNull(message = "La materia es obligatoria.")
        @Positive(message = "El ID de la materia debe ser un número positivo válido.")
        Integer subjectId,

        @NotNull(message = "El tipo de curso es obligatorio.")
        @Positive(message = "El ID del tipo de curso debe ser un número positivo válido.")
        Integer courseTypeId,

        // opcional: si no viene, se hereda el esquema del plan de estudios
        @Positive(message = "El ID del esquema debe ser un número positivo válido.")
        Integer periodSchemeId
) {}
