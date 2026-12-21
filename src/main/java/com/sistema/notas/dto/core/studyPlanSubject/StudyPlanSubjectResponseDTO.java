package com.sistema.notas.dto.core.studyPlanSubject;

import java.time.LocalDateTime;

public record StudyPlanSubjectResponseDTO(
        Integer id,
        Integer creditUnits,
        Integer weeklyHours,
        Boolean isMandatory,
        Integer sortOrder,
        LocalDateTime createdAt,
        String studyPlanName,
        String degreeName,
        String subjectName,
        String subjectCode,
        String courseTypeName,
        String periodSchemeName
) {}
