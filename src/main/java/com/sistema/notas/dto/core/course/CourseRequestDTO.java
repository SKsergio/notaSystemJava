package com.sistema.notas.dto.core.course;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CourseRequestDTO(
        @JsonProperty("valorityUnity")
        @NotNull(message = "La unidad Valorativa obligatoria") 
        Double valorityUnity,

        @NotBlank(message = "El tipo de evaluacion es obligatorio")
        @Size(max = 150, message = "El tipo de evaluacion no puede tener más de 150 caracteres")
        String evaluationMode,

        @NotNull(message = "La disponibilidad/capacidad es obligatoria.")
        @Min(value = 1, message = "La capacidad mínima debe ser de al menos 1 alumno.")
        Integer ability,

        @NotNull(message = "El tipo de curso es obligatorio.")
        @Positive(message = "El ID del tipo de curso debe ser un número positivo válido.")
        Integer courseTypeId,

        //este puede ser nulo papu
        @Positive(message = "El ID del curso a relacionar debe ser un número positivo válido.")
        Integer parentId,

        @Positive(message = "El ID del plan de la materia debe ser un número positivo válido.")
        Integer studyPlanSubjectId,

        @NotNull(message = "El ciclo académico es obligatorio.")
        @Positive(message = "El ID del ciclo academico debe ser un número positivo válido.")
        Integer academicCycleId,

        @NotNull(message = "El maestro asignado es obligatorio.")
        @Positive(message = "El ID del Docente debe ser un número positivo válido.")
        Integer teacherId,

        @NotNull(message = "La Materia asignada al curso es obligatoria.")
        @Positive(message = "El ID de la Materia debe ser un número positivo válido.")
        Integer subjectId,

        LocalDate startDate,
        LocalDate endDate
) {
}
