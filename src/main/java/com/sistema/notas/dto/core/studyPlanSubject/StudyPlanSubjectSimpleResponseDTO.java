package com.sistema.notas.dto.core.studyPlanSubject;

// para selects: materias de un plan (y opcionalmente de un grado)
public record StudyPlanSubjectSimpleResponseDTO(
        Integer id,
        Integer sortOrder,
        Integer subjectId,
        String subjectName,
        Integer degreeId,
        String degreeName
) {}
