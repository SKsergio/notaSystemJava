package com.sistema.notas.dto.catalogues.StudyPlan;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StudyPlanResponseDTO(
        Integer id,
        String name,
        String version,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        LocalDateTime createdAt,
        String educationLevelName,
        String periodSchemeName
) {}
