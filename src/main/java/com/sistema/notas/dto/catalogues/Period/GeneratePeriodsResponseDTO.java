package com.sistema.notas.dto.catalogues.Period;

import java.util.List;

public record GeneratePeriodsResponseDTO(
        int periodsCreated,
        List<CourseResult> updatedCourses,
        List<CourseResult> skippedCourses
) {
    public record CourseResult(Integer courseId, String courseName, String detail) {
    }
}
