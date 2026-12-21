package com.sistema.notas.dto.catalogues.CourseType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseTypeRequestDTO(
        @NotBlank(message = "El nombre es obligatorio y no puede venir vacio")
        @Size(max = 100, message = "El nombre no puede tener mas de 100 caracteres")
        String name,

        @NotBlank(message = "El código es obligatorio")
        @Size(max = 25, message = "El codigo no puede tener mas de 25 caracteres")
        String code,

        @NotNull(message = "Debe indicar si el tipo de curso requiere ciclo.")
        Boolean requireCycle,

        @NotNull(message = "Debe indicar si el tipo de curso es de refuerzo.")
        Boolean isReinforcement,

        @NotBlank(message = "El modo de evaluación por defecto es obligatorio.")
        @Size(max = 50, message = "El modo de evaluación no puede tener mas de 50 caracteres")
        String defaultEvaluationMode,

        @NotNull(message = "Debe indicar si el tipo de curso emite certificado.")
        Boolean issuesCertificate
) {
    public CourseTypeRequestDTO {
        if (name != null) name = name.trim().toUpperCase();
        if (code != null) code = code.trim().toUpperCase();
        if (defaultEvaluationMode != null) defaultEvaluationMode = defaultEvaluationMode.trim().toUpperCase();
    }
}
