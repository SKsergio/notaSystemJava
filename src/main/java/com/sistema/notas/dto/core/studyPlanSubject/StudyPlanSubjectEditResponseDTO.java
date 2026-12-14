package com.sistema.notas.dto.core.studyPlanSubject;

public record StudyPlanSubjectEditResponseDTO(
        Integer id,
        Integer creditUnits,
        Integer weeklyHours,
        Boolean isMandatory,
        Integer sortOrder,
        Integer studyPlanId,
        Integer degreeId,
        Integer subjectId,
        Integer courseTypeId,
        Integer periodSchemeId
) {}
