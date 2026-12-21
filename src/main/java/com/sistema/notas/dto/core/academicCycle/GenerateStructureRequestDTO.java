package com.sistema.notas.dto.core.academicCycle;

import jakarta.validation.Valid;

import java.util.List;

// Las materias que no vengan en la lista se asignan al tutor del ciclo
public record GenerateStructureRequestDTO(
        List<@Valid SubjectTeacherDTO> teachers
) {
}
