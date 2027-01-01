package com.sistema.notas.dto.core.course;
import java.time.LocalDate;

public record CourseEditResponseDTO(
        Integer id,
        String label,
        Double recoveryPercentage,
        Double valorityUnity,
        String evaluationMode,
        Integer ability,
        Integer courseTypeId,
        Integer parentId,
        Integer studyPlanSubjectId,
        Integer academicCycleId,
        Integer teacherId,
        Integer subjectId,
        LocalDate startDate,
        LocalDate endDate
) {
}