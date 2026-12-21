package com.sistema.notas.dto.core.academicCycle;

import com.sistema.notas.entity.enums.StatusEnum;

public record AcademicCycleSimpleResponseDTO(
    Integer id,
    StatusEnum status,
    String fullName,
    String code,
    String sectionName,
    String degreeName,
    String tutorName
) {
}
