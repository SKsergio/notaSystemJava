package com.sistema.notas.dto.core.academicCycle;

import java.time.LocalDate;

import com.sistema.notas.entity.enums.StatusEnum;

public record AcademicCycleResponseDTO(
        Integer id,
        Integer ability,
        String fullName,
        String code,
        Integer year,
        LocalDate startDate,
        LocalDate endDate,
        StatusEnum status,
        String sectionName,
        String degreeName,
        String tutorName,
        String studyPlanName
) {
}
