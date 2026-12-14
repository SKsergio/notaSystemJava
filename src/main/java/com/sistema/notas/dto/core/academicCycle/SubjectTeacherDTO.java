package com.sistema.notas.dto.core.academicCycle;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Docente que impartira una materia del plan al generar la estructura del ciclo
public record SubjectTeacherDTO(
        @NotNull(message = "La materia del plan es obligatoria.")
        @Positive(message = "El ID de la materia del plan debe ser un número positivo válido.")
        Integer studyPlanSubjectId,

        @NotNull(message = "El docente es obligatorio.")
        @Positive(message = "El ID del docente debe ser un número positivo válido.")
        Integer teacherId
) {
}
