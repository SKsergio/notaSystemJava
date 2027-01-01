package com.sistema.notas.dto.core.grades;

public record CourseAverageDTO(
                Integer courseId,
                String courseName,
                Double originalScore, // nota obtenida en el curso
                Double recoveryScore, // puntos que suman las reposiciones (0 si no hubo)
                Double finalScore, // originalScore + recoveryScore, maximo 10
                Double evaluatedPercentage,
                String status) {
}
