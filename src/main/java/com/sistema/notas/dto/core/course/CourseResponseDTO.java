package com.sistema.notas.dto.core.course;
import java.time.LocalDate;

import com.sistema.notas.entity.enums.StatusEnum;

public record CourseResponseDTO(
    Integer id,
    String name,
    String code,
    String evaluationMode,
    Integer ability,
    String teacherName,
    String parentName,
    String studyPlanSubjectName,
    String courseTypeName,
    String academicCycleName,
    String subjectName,
    Integer totalStudents,
    StatusEnum status,
    int year,
    Double valorityUnity,
    LocalDate startDate,
    LocalDate endDate
) {
}
