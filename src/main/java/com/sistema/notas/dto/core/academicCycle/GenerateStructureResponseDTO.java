package com.sistema.notas.dto.core.academicCycle;

import java.util.List;

public record GenerateStructureResponseDTO(
        int coursesCreated,
        int periodsCreated,
        List<SubjectResult> createdCourses,
        List<SubjectResult> skippedSubjects
) {
    public record SubjectResult(Integer studyPlanSubjectId, String subjectName, Integer courseId, String detail) {
    }
}
