package com.sistema.notas.dto.core.course;
import java.time.LocalDate;

public record CourseEditResponseDTO(
        Integer id,
        double valorityUnity,
        Integer gradeDetailId,
        Integer teacherId,
        Integer subjectId,
        LocalDate startDate,
        LocalDate endDate
) {
}
