package com.sistema.notas.dto.catalogues.EducationLevel;

import java.time.LocalDateTime;

public record EducationLevelResponseDTO(
        Integer id,
        String name,
        String code,
        LocalDateTime createdAt,
        Boolean usesStudyPlan,
        String periodSchemeName
) {}
